package tn.ghaith.dao;

import tn.ghaith.model.Historique;

import java.util.List;

public class HistoriqueDao extends GenericDao<Historique> {

    public HistoriqueDao() {
        super(Historique.class);
    }

    /** Jointure : derniers evenements avec le don concerne (journal de l'admin). */
    public List<Historique> derniers(int max) {
        return em().createQuery(
                "SELECT h FROM Historique h JOIN FETCH h.don d ORDER BY h.date DESC, h.id DESC", Historique.class)
            .setMaxResults(max)
            .getResultList();
    }
}
