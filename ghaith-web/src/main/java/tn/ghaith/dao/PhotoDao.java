package tn.ghaith.dao;

import tn.ghaith.model.Photo;
import tn.ghaith.model.TypePhoto;

import java.util.Optional;

public class PhotoDao extends GenericDao<Photo> {

    public PhotoDao() {
        super(Photo.class);
    }

    /** Premiere photo d'un type donne pour un don (sert de vignette dans les listes). */
    public Optional<Photo> premiere(Long donId, TypePhoto type) {
        return em().createQuery(
                "SELECT p FROM Photo p WHERE p.don.id = :don AND p.type = :type ORDER BY p.id", Photo.class)
            .setParameter("don", donId)
            .setParameter("type", type)
            .setMaxResults(1)
            .getResultStream()
            .findFirst();
    }
}
