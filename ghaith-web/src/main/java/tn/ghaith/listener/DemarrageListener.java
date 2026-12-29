package tn.ghaith.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import tn.ghaith.dao.JpaUtil;
import tn.ghaith.model.Gouvernorat;
import tn.ghaith.service.DonService;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Demarrage / arret de l'application :
 *  1. cree l'EntityManagerFactory (Hibernate cree les tables si besoin) ;
 *  2. charge les donnees de demonstration si la base est vide ;
 *  3. lance une tache planifiee qui passe en EXPIRE les dons trop vieux (toutes les heures).
 */
@WebListener
public class DemarrageListener implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(DemarrageListener.class.getName());
    private ScheduledExecutorService planificateur;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.setProperty("java.awt.headless", "true");
        // Liste des 24 gouvernorats, disponible dans toutes les JSP : ${gouvernorats}
        sce.getServletContext().setAttribute("gouvernorats", Gouvernorat.values());
        // Version des fichiers CSS et JS : change a chaque demarrage, ainsi le navigateur
        // ne garde pas une ancienne feuille de style apres une mise a jour du site
        sce.getServletContext().setAttribute("version", System.currentTimeMillis() / 1000);
        JpaUtil.init();
        JpaUtil.horsRequete(() -> {
            try {
                DonneesDemo.chargerSiVide();
            } catch (RuntimeException e) {
                LOG.log(Level.SEVERE, "Chargement des données de démo impossible", e);
            }
        });

        planificateur = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "ghaith-expiration");
            t.setDaemon(true);
            return t;
        });
        planificateur.scheduleAtFixedRate(() -> JpaUtil.horsRequete(() -> {
            try {
                int n = new DonService().expirerDons();
                if (n > 0) LOG.info(n + " don(s) expiré(s)");
            } catch (RuntimeException e) {
                LOG.log(Level.WARNING, "Tâche d'expiration en échec", e);
            }
        }), 1, 60, TimeUnit.MINUTES);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (planificateur != null) planificateur.shutdownNow();
        JpaUtil.fermer();
    }
}
