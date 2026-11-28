package tn.ghaith.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.ghaith.model.Utilisateur;
import tn.ghaith.service.MetierException;
import tn.ghaith.service.UtilisateurService;

import java.io.IOException;

/** Creation d'un compte UTILISATEUR (donateur et/ou transporteur). */
@WebServlet(name = "InscriptionServlet", urlPatterns = "/inscription")
public class InscriptionServlet extends BaseServlet {

    private final UtilisateurService utilisateurService = new UtilisateurService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("csrf", jetonCsrf(req.getSession()));
        vue(req, resp, "inscription");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        verifierCsrf(req);
        try {
            Utilisateur u = utilisateurService.inscrire(
                    req.getParameter("nom"), req.getParameter("prenom"), req.getParameter("email"),
                    req.getParameter("telephone"), req.getParameter("gouvernorat"),
                    req.getParameter("motDePasse"), req.getParameter("confirmation"));
            req.getSession().invalidate();
            req.getSession(true).setAttribute("utilisateur", new UtilisateurSession(u));
            succes(req, "Bienvenue sur Ghaith, " + u.getPrenom() + " ! Vous pouvez déclarer un don ou ajouter un véhicule pour devenir bénévole.");
            rediriger(req, resp, "/");
        } catch (MetierException e) {
            // On reaffiche le formulaire avec les valeurs saisies (sauf les mots de passe)
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("csrf", jetonCsrf(req.getSession()));
            vue(req, resp, "inscription");
        }
    }
}
