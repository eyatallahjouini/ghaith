package tn.ghaith.dao;

import tn.ghaith.model.Mission;
import tn.ghaith.model.StatutDon;

import java.util.List;
import java.util.Optional;

public class MissionDao extends GenericDao<Mission> {

    public MissionDao() {
        super(Mission.class);
    }

    /** Jointure : les missions d'un transporteur avec leur don (JOIN FETCH = charge en une requete). */
    public List<Mission> parTransporteur(Long transporteurId) {
        return em().createQuery(
                "SELECT m FROM Mission m JOIN FETCH m.don d " +
                "WHERE m.transporteur.id = :id ORDER BY m.dateAcceptation DESC", Mission.class)
            .setParameter("id", transporteurId)
            .getResultList();
    }

    /** Nombre de dons en LITIGE transportes par ce benevole (pour lever, ou non, sa suspension). */
    public long nombreLitigesOuverts(Long transporteurId) {
        return em().createQuery(
                "SELECT COUNT(m) FROM Mission m WHERE m.transporteur.id = :id AND m.don.statut = :litige", Long.class)
            .setParameter("id", transporteurId)
            .setParameter("litige", StatutDon.LITIGE)
            .getSingleResult();
    }

    /** Retrouve la mission a partir du jeton contenu dans le QR code. */
    public Optional<Mission> parQrToken(String token) {
        return em().createQuery("SELECT m FROM Mission m WHERE m.qrToken = :token", Mission.class)
            .setParameter("token", token)
            .getResultStream()
            .findFirst();
    }
}
