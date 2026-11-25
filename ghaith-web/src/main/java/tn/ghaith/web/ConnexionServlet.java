package tn.ghaith.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tn.ghaith.model.Utilisateur;
import tn.ghaith.service.UtilisateurService;

import java.io.IOException;
import java.util.Optional;

/** Connexion par email + mot de passe. */
@WebServlet(name = "ConnexionServlet", urlPatterns = "/login")
public class ConnexionServlet extends BaseServlet {

    private final UtilisateurService utilisateurService = new UtilisateurService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (moi(req) != null) {
            rediriger(req, resp, "/");
            return;
        }
        req.getSession(); // cree la session pour le jeton CSRF du formulaire
        req.setAttribute("csrf", jetonCsrf(req.getSession()));
        vue(req, resp, "connexion");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        verifierCsrf(req);
        String email = req.getParameter("email");
        Optional<Utilisateur> u = utilisateurService.authentifier(email, req.getParameter("motDePasse"));
        if (u.isEmpty()) {
            req.setAttribute("erreur", "Email ou mot de passe incorrect.");
            req.setAttribute("email", email);
            req.setAttribute("retour", req.getParameter("retour"));
            req.setAttribute("csrf", jetonCsrf(req.getSession()));
            vue(req, resp, "connexion");
            return;
        }
        // Nouvelle session apres connexion : protege contre la fixation de session
        req.getSession().invalidate();
        HttpSession session = req.getSession(true);
        session.setAttribute("utilisateur", new UtilisateurSession(u.get()));

        String retour = req.getParameter("retour");
        if (retour != null && retour.startsWith("/") && !retour.startsWith("//")) {
            rediriger(req, resp, retour);
        } else {
            rediriger(req, resp, u.get().isAdmin() ? "/admin" : "/");
        }
    }
}
