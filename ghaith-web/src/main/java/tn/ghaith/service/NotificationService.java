package tn.ghaith.service;

import tn.ghaith.dao.NotificationDao;
import tn.ghaith.dao.UtilisateurDao;
import tn.ghaith.model.Notification;
import tn.ghaith.model.Utilisateur;

/** Cree les notifications internes (pas d'email : tout reste dans l'application). */
public class NotificationService {

    private final NotificationDao notificationDao = new NotificationDao();
    private final UtilisateurDao utilisateurDao = new UtilisateurDao();

    public void notifier(Utilisateur destinataire, String message, String lien) {
        if (destinataire == null) return;
        notificationDao.ajouter(new Notification(destinataire, tronquer(message), lien));
    }

    public void notifierAdmins(String message, String lien) {
        for (Utilisateur admin : utilisateurDao.admins()) {
            notifier(admin, message, lien);
        }
    }

    private static String tronquer(String s) {
        return s.length() <= 300 ? s : s.substring(0, 297) + "...";
    }
}
