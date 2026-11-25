package tn.ghaith.dao;

import tn.ghaith.model.Vehicule;

import java.util.List;

public class VehiculeDao extends GenericDao<Vehicule> {

    public VehiculeDao() {
        super(Vehicule.class);
    }

    public List<Vehicule> actifsDe(Long proprietaireId) {
        return em().createQuery(
                "SELECT v FROM Vehicule v WHERE v.proprietaire.id = :id AND v.actif = true ORDER BY v.id", Vehicule.class)
            .setParameter("id", proprietaireId)
            .getResultList();
    }

    public boolean immatriculationExiste(String immatriculation) {
        return em().createQuery(
                "SELECT COUNT(v) FROM Vehicule v WHERE UPPER(v.immatriculation) = UPPER(:immat)", Long.class)
            .setParameter("immat", immatriculation.trim())
            .getSingleResult() > 0;
    }
}
