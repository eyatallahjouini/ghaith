package tn.ghaith.dao;

import tn.ghaith.model.Notification;

import java.util.List;

public class NotificationDao extends GenericDao<Notification> {

    public NotificationDao() {
        super(Notification.class);
    }

    public List<Notification> dernieres(Long utilisateurId, int max) {
        return em().createQuery(
                "SELECT n FROM Notification n WHERE n.destinataire.id = :id ORDER BY n.dateCreation DESC, n.id DESC",
                Notification.class)
            .setParameter("id", utilisateurId)
            .setMaxResults(max)
            .getResultList();
    }

    public long nonLues(Long utilisateurId) {
        return em().createQuery(
                "SELECT COUNT(n) FROM Notification n WHERE n.destinataire.id = :id AND n.lue = false", Long.class)
            .setParameter("id", utilisateurId)
            .getSingleResult();
    }

    /** Mise a jour en masse en JPQL (UPDATE), dans une transaction. */
    public int toutMarquerLu(Long utilisateurId) {
        return em().createQuery("UPDATE Notification n SET n.lue = true WHERE n.destinataire.id = :id AND n.lue = false")
            .setParameter("id", utilisateurId)
            .executeUpdate();
    }
}
