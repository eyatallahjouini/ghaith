package tn.ghaith.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.ghaith.dao.AssociationDao;
import tn.ghaith.dao.BeneficiaireDao;
import tn.ghaith.dao.DemandeDao;
import tn.ghaith.dao.DonDao;
import tn.ghaith.dao.VehiculeDao;
import tn.ghaith.model.*;
import tn.ghaith.service.DonService;
import tn.ghaith.service.MetierException;
import tn.ghaith.service.Validation;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Espace donateur :
 *  GET  /dons            mes dons
 *  GET  /dons/nouveau    formulaire       POST /dons/nouveau    declaration (avec photos)
 *  GET  /dons/detail     fiche du don (actions selon le profil et le statut)
 *  GET  /dons/modifier   formulaire       POST /dons/modifier   enregistrement
 *  POST /dons/supprimer
 */
@WebServlet(name = "DonServlet", urlPatterns = {"/dons", "/dons/*"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 20 * 1024 * 1024)
public class DonServlet extends BaseServlet {

    private final DonDao donDao = new DonDao();
    private final VehiculeDao vehiculeDao = new VehiculeDao();
    private final AssociationDao associationDao = new AssociationDao();
    private final BeneficiaireDao beneficiaireDao = new BeneficiaireDao();
    private final DemandeDao demandeDao = new DemandeDao();
    private final DonService donService = new DonService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getPathInfo() == null ? "/" : req.getPathInfo();
        switch (action) {
            case "/":
                req.setAttribute("dons", donDao.parDonateur(moi(req).getId()));
                vue(req, resp, "dons/liste");
                break;
            case "/nouveau":
                preparerFormulaire(req, new Don());
                vue(req, resp, "dons/formulaire");
                break;
            case "/detail":
                afficherDetail(req, resp);
                break;
            case "/modifier": {
                Don don = chargerDon(req);
                if (!moi(req).isAdmin() && !don.getDonateur().getId().equals(moi(req).getId())) {
                    throw MetierException.interdit("Vous ne pouvez modifier que vos propres dons.");
                }
                preparerFormulaire(req, don);
                vue(req, resp, "dons/formulaire");
                break;
            }
            default:
                introuvable(resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        verifierCsrf(req);
        String action = req.getPathInfo() == null ? "/" : req.getPathInfo();
        Utilisateur moi = moi(req);
        switch (action) {
            case "/nouveau": {
                Don don = lireFormulaire(req);
                try {
                    List<Photo> photos = new ArrayList<>();
                    for (String champ : new String[]{"photo1", "photo2", "photo3"}) {
                        Photo p = lirePhoto(req, champ, TypePhoto.DON);
                        if (p != null) photos.add(p);
                    }
                    if (photos.isEmpty()) throw new MetierException("Ajoutez au moins une photo du don.");
                    donService.declarer(moi, don, photos);
                } catch (MetierException e) {
                    req.setAttribute("erreur", e.getMessage());
                    preparerFormulaire(req, don);
                    vue(req, resp, "dons/formulaire");
                    return;
                }
                succes(req, "Merci ! Votre don a été envoyé. L'équipe Ghaith va le vérifier.");
                rediriger(req, resp, "/dons/detail?id=" + don.getId());
                break;
            }
            case "/modifier": {
                Don don = chargerDon(req);
                Don valeurs = lireFormulaire(req);
                try {
                    donService.modifier(moi, don, valeurs);
                } catch (MetierException e) {
                    req.setAttribute("erreur", e.getMessage());
                    valeurs.setId(don.getId());
                    preparerFormulaire(req, valeurs);
                    vue(req, resp, "dons/formulaire");
                    return;
                }
                succes(req, "Don modifié.");
                rediriger(req, resp, "/dons/detail?id=" + don.getId());
                break;
            }
            case "/supprimer": {
                Don don = chargerDon(req);
                donService.supprimer(moi, don);
                succes(req, "Don supprimé.");
                rediriger(req, resp, moi.isAdmin() ? "/admin/dons" : "/dons");
                break;
            }
            default:
                introuvable(resp);
        }
    }

    private void afficherDetail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur moi = moi(req);
        Don don = chargerDon(req);
        boolean estDonateur = don.getDonateur().getId().equals(moi.getId());
        boolean estTransporteur = don.getMissions().stream()
                .anyMatch(m -> m.getTransporteur().getId().equals(moi.getId()));
        // Un don pret a transporter n'est visible que des benevoles de son gouvernorat (regle de zone)
        boolean visibleCommeBenevole = don.isPretATransporter() && !don.estDestineA(moi) && don.getGouvernorat() == moi.getGouvernorat();
        if (!moi.isAdmin() && !estDonateur && !estTransporteur && !visibleCommeBenevole) {
            throw MetierException.interdit("Ce don n'est pas visible pour vous.");
        }
        req.setAttribute("don", don);
        req.setAttribute("mission", don.getMission());
        req.setAttribute("estDonateur", estDonateur);
        req.setAttribute("estTransporteur", estTransporteur);

        if (don.isPretATransporter() && !estDonateur && !moi.isAdmin()) {
            // Seuls les vehicules dont la capacite (kg) suffit pour le poids du don sont proposes
            List<Vehicule> compatibles = vehiculeDao.actifsDe(moi.getId()).stream()
                    .filter(v -> DonService.peutPorter(v, don))
                    .collect(Collectors.toList());
            req.setAttribute("vehiculesCompatibles", compatibles);
            req.setAttribute("aDesVehicules", !vehiculeDao.actifsDe(moi.getId()).isEmpty());
        }
        if (moi.isAdmin()) {
            req.setAttribute("associations", associationDao.actives());
            req.setAttribute("demandes", demandeDao.parDon(don.getId()));
            req.setAttribute("beneficiaires", beneficiaireDao.tousAvecAssociation());
        }
        vue(req, resp, "dons/detail");
    }

    private Don chargerDon(HttpServletRequest req) {
        return donDao.trouver(Validation.id(req.getParameter("id")))
                .orElseThrow(() -> MetierException.introuvable("Don"));
    }

    private void preparerFormulaire(HttpServletRequest req, Don don) {
        if (don.getId() == null && don.getTelephoneContact() == null) {
            Utilisateur moi = moi(req);
            don.setTelephoneContact(moi.getTelephone());
            don.setGouvernorat(moi.getGouvernorat());
        }
        req.setAttribute("don", don);
        req.setAttribute("categories", CategorieDon.values());
    }

    /** Recopie les champs du formulaire dans un objet Don (non enregistre). */
    private Don lireFormulaire(HttpServletRequest req) {
        Don d = new Don();
        d.setTitre(req.getParameter("titre"));
        d.setDescription(req.getParameter("description"));
        d.setCategorie(Validation.enumerationOptionnelle(CategorieDon.class, req.getParameter("categorie")));
        d.setQuantite(req.getParameter("quantite"));
        d.setPoidsKg(Validation.entierOptionnel(req.getParameter("poidsKg")));
        d.setAdresseRecuperation(req.getParameter("adresseRecuperation"));
        d.setGouvernorat(Gouvernorat.depuisTexte(req.getParameter("gouvernorat")));
        d.setTelephoneContact(req.getParameter("telephoneContact"));
        String limite = req.getParameter("dateLimite");
        if (limite != null && !limite.isBlank()) {
            try {
                d.setDateLimite(LocalDate.parse(limite));
            } catch (DateTimeParseException e) {
                d.setDateLimite(null);
            }
        }
        return d;
    }
}
