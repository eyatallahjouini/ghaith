package tn.ghaith.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.ghaith.dao.JpaUtil;
import tn.ghaith.dao.NotificationDao;
import tn.ghaith.model.Notification;
import tn.ghaith.model.Utilisateur;
import tn.ghaith.service.Validation;

import java.io.IOException;

/** Liste des notifications ; un clic sur une notification la marque comme lue puis ouvre la page liee. */
@WebServlet(name = "NotificationServlet", urlPatterns = {"/notifications", "/notifications/*"})
public class NotificationServlet extends BaseServlet {

    private final NotificationDao notificationDao = new NotificationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur moi = moi(req);
        if ("/ouvrir".equals(req.getPathInfo())) {
            Notification n = notificationDao.trouver(Validation.id(req.getParameter("id"))).orElse(null);
            if (n == null || !n.getDestinataire().getId().equals(moi.getId())) {
                introuvable(resp);
                return;
            }
            JpaUtil.tx(() -> n.setLue(true));
            rediriger(req, resp, n.getLien() == null ? "/notifications" : n.getLien());
            return;
        }
        req.setAttribute("notifications", notificationDao.dernieres(moi.getId(), 100));
        vue(req, resp, "notifications");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        verifierCsrf(req);
        JpaUtil.tx(() -> notificationDao.toutMarquerLu(moi(req).getId()));
        rediriger(req, resp, "/notifications");
    }
}
