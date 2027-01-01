package tn.ghaith.dao;

import tn.ghaith.model.Demande;
import tn.ghaith.model.StatutDemande;

import java.util.List;

public class DemandeDao extends GenericDao<Demande> {

    public DemandeDao() {
        super(Demande.class);
    }

    public List<Demande> parDemandeur(Long utilisateurId) {
        return em().createQuery(
                "SELECT x FROM Demande x JOIN FETCH x.don " +
                "WHERE x.demandeur.id = :id ORDER BY x.dateCreation DESC", Demande.class)
            .setParameter("id", utilisateurId)
            .getResultList();
    }

    /** Les demandes d'un don, la plus ancienne en premier. */
    public List<Demande> parDon(Long donId) {
        return em().createQuery(
                "SELECT x FROM Demande x JOIN FETCH x.demandeur " +
                "WHERE x.don.id = :id ORDER BY x.dateCreation", Demande.class)
            .setParameter("id", donId)
            .getResultList();
    }

    /** Toutes les demandes que l'administrateur doit traiter. */
    public List<Demande> enAttente() {
        return em().createQuery(
                "SELECT x FROM Demande x JOIN FETCH x.don JOIN FETCH x.demandeur " +
                "WHERE x.statut = :statut ORDER BY x.dateCreation", Demande.class)
            .setParameter("statut", StatutDemande.EN_ATTENTE)
            .getResultList();
    }
}
