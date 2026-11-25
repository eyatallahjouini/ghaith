package tn.ghaith.dao;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

/** Operations CRUD communes a toutes les entites. */
public abstract class GenericDao<T> {

    private final Class<T> classe;

    protected GenericDao(Class<T> classe) {
        this.classe = classe;
    }

    protected EntityManager em() {
        return JpaUtil.em();
    }

    public Optional<T> trouver(Long id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(em().find(classe, id));
    }

    public List<T> tous() {
        return em().createQuery("SELECT e FROM " + classe.getSimpleName() + " e ORDER BY e.id", classe)
                   .getResultList();
    }

    public long compter() {
        return em().createQuery("SELECT COUNT(e) FROM " + classe.getSimpleName() + " e", Long.class)
                   .getSingleResult();
    }

    /** Insertion (persist) : a appeler dans JpaUtil.tx(...). */
    public T ajouter(T entite) {
        em().persist(entite);
        return entite;
    }

    public void supprimer(T entite) {
        em().remove(entite);
    }
}
