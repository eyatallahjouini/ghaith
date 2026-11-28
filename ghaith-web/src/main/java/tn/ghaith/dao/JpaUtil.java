package tn.ghaith.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.Persistence;
import tn.ghaith.service.MetierException;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Point d'acces unique a JPA.
 *
 * - Une seule EntityManagerFactory pour toute l'application (couteuse a creer).
 * - Un EntityManager par requete HTTP : JpaFilter l'ouvre au debut et le ferme a la fin.
 *   Les DAO recuperent l'EntityManager courant avec JpaUtil.em().
 * - tx(...) execute un bloc de code dans une transaction (commit ou rollback).
 */
public final class JpaUtil {

    private static EntityManagerFactory emf;
    private static final ThreadLocal<EntityManager> COURANT = new ThreadLocal<>();

    private JpaUtil() { }

    public static synchronized void init() {
        if (emf != null) return;
        Map<String, String> surcharges = new HashMap<>();
        lireEnv("GHAITH_DB_URL", "jakarta.persistence.jdbc.url", surcharges);
        lireEnv("GHAITH_DB_USER", "jakarta.persistence.jdbc.user", surcharges);
        lireEnv("GHAITH_DB_PASSWORD", "jakarta.persistence.jdbc.password", surcharges);
        emf = Persistence.createEntityManagerFactory("ghaithPU", surcharges);
    }

    private static void lireEnv(String variable, String propriete, Map<String, String> cible) {
        String valeur = System.getenv(variable);
        if (valeur == null) valeur = System.getProperty(variable);
        if (valeur != null && !valeur.isBlank()) cible.put(propriete, valeur);
    }

    public static synchronized void fermer() {
        if (emf != null && emf.isOpen()) emf.close();
        emf = null;
    }

    /** Ouvre l'EntityManager du thread courant (appele par JpaFilter). */
    public static void ouvrir() {
        if (COURANT.get() == null) COURANT.set(emf.createEntityManager());
    }

    /** Ferme l'EntityManager du thread courant (appele par JpaFilter). */
    public static void liberer() {
        EntityManager em = COURANT.get();
        COURANT.remove();
        if (em != null) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            em.close();
        }
    }

    public static EntityManager em() {
        EntityManager em = COURANT.get();
        if (em == null) throw new IllegalStateException("Aucun EntityManager ouvert pour ce thread");
        return em;
    }

    /** Execute une action d'ecriture dans une transaction. */
    public static void tx(Runnable action) {
        tx(() -> { action.run(); return null; });
    }

    public static <T> T tx(Supplier<T> action) {
        EntityTransaction t = em().getTransaction();
        boolean proprietaire = !t.isActive(); // transactions imbriquees : seule la plus externe commit
        if (proprietaire) t.begin();
        try {
            T resultat = action.get();
            if (proprietaire) t.commit();
            return resultat;
        } catch (RuntimeException e) {
            if (proprietaire && t.isActive()) t.rollback();
            if (estConflitDeVersion(e)) {
                // @Version (verrou optimiste) : quelqu'un a modifie la meme ligne pendant notre traitement
                throw new MetierException("Ces données viennent d'être modifiées par quelqu'un d'autre. "
                        + "Rechargez la page et recommencez.", 409);
            }
            throw e;
        }
    }

    private static boolean estConflitDeVersion(Throwable e) {
        for (Throwable c = e; c != null; c = c.getCause()) {
            if (c instanceof OptimisticLockException || c instanceof org.hibernate.StaleStateException) return true;
        }
        return false;
    }

    /** Pour le code hors requete HTTP (initialisation, taches planifiees). */
    public static void horsRequete(Runnable action) {
        boolean dejaOuvert = COURANT.get() != null;
        if (!dejaOuvert) ouvrir();
        try {
            action.run();
        } finally {
            if (!dejaOuvert) liberer();
        }
    }
}
