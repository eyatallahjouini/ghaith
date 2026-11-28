package tn.ghaith.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.ghaith.dao.VehiculeDao;
import tn.ghaith.model.TypeVehicule;
import tn.ghaith.model.Utilisateur;
import tn.ghaith.service.UtilisateurService;
import tn.ghaith.service.Validation;

import java.io.IOException;

/** Profil : coordonnees, mot de passe et vehicules (declarer un vehicule = devenir benevole). */
@WebServlet(name = "ProfilServlet", urlPatterns = "/profil")
public class ProfilServlet extends BaseServlet {

    private final UtilisateurService utilisateurService = new UtilisateurService();
    private final VehiculeDao vehiculeDao = new VehiculeDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("vehicules", vehiculeDao.actifsDe(moi(req).getId()));
        req.setAttribute("typesVehicule", TypeVehicule.values());
        vue(req, resp, "profil");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        verifierCsrf(req);
        Utilisateur moi = moi(req);
        String action = req.getParameter("action");
        if ("coordonnees".equals(action)) {
            utilisateurService.modifierProfil(moi, req.getParameter("telephone"), req.getParameter("gouvernorat"));
            succes(req, "Coordonnées enregistrées.");
        } else if ("motDePasse".equals(action)) {
            utilisateurService.changerMotDePasse(moi, req.getParameter("actuel"), req.getParameter("nouveau"),
                    req.getParameter("confirmation"));
            succes(req, "Mot de passe modifié.");
        } else if ("ajouterVehicule".equals(action)) {
            utilisateurService.ajouterVehicule(moi, req.getParameter("type"), req.getParameter("marque"),
                    req.getParameter("immatriculation"), req.getParameter("capaciteKg"));
            succes(req, "Véhicule ajouté : vous pouvez maintenant accepter des missions de transport.");
        } else if ("retirerVehicule".equals(action)) {
            utilisateurService.retirerVehicule(moi, Validation.id(req.getParameter("vehiculeId")));
            succes(req, "Véhicule retiré.");
        }
        rediriger(req, resp, "/profil");
    }
}
