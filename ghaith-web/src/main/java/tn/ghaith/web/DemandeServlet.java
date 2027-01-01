package tn.ghaith.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.ghaith.dao.DemandeDao;
import tn.ghaith.dao.DonDao;
import tn.ghaith.model.Don;
import tn.ghaith.model.Gouvernorat;
import tn.ghaith.model.StatutDon;
import tn.ghaith.model.Utilisateur;
import tn.ghaith.service.DemandeService;
import tn.ghaith.service.DonService;
import tn.ghaith.service.MetierException;
import tn.ghaith.service.Validation;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Espace de la personne qui veut recevoir un don (avec un compte) :
 *  GET  /demandes             dons disponibles en Tunisie (filtre ?gouvernorat=), mes demandes, mes dons a recevoir
 *  GET  /demandes/qr?id=      QR code de livraison d'un don qui m'est destine
 *  POST /demandes/nouvelle    demander un don
 *  POST /demandes/probleme    signaler un probleme sur un don livre
 */
@WebServlet(name = "DemandeServlet", urlPatterns = {"/demandes", "/demandes/*"})
public class DemandeServlet extends BaseServlet {

    private final DonDao donDao = new DonDao();
    private final DemandeDao demandeDao = new DemandeDao();
    private final DemandeService demandeService = new DemandeService();
    private final DonService donService = new DonService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur moi = moi(req);
        if ("/qr".equals(req.getPathInfo())) {
            MissionServlet.envoyerQr(req, resp, monDon(req));
            return;
        }
        if (req.getPathInfo() != null && !"/".equals(req.getPathInfo())) {
            introuvable(resp);
            return;
        }
        List<Don> mesDons = donDao.destinesA(moi.getId());
        req.setAttribute("aRecevoir", mesDons.stream().filter(d -> !d.getStatut().isFinal()).collect(Collectors.toList()));
        req.setAttribute("recus", mesDons.stream().filter(d -> d.getStatut() == StatutDon.CONFIRME).collect(Collectors.toList()));
        req.setAttribute("demandes", demandeDao.parDemandeur(moi.getId()));
        req.setAttribute("disponibles", donDao.aDemander(moi, Gouvernorat.depuisTexte(req.getParameter("gouvernorat"))));
        vue(req, resp, "demandes");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        verifierCsrf(req);
        String action = req.getPathInfo() == null ? "/" : req.getPathInfo();
        switch (action) {
            case "/nouvelle": {
                Don don = chargerDon(req);
                demandeService.demander(moi(req), don, req.getParameter("raison"), req.getParameter("adresse"));
                succes(req, "Demande envoyée. Vous recevrez une notification dès qu'elle sera étudiée.");
                rediriger(req, resp, "/demandes");
                break;
            }
            case "/probleme": {
                Don don = monDon(req);
                donService.signalerLitige(don.getBeneficiaire(), don, req.getParameter("description"));
                succes(req, "Votre signalement a été transmis à l'équipe Ghaith.");
                rediriger(req, resp, "/demandes");
                break;
            }
            default:
                introuvable(resp);
        }
    }

    private Don chargerDon(HttpServletRequest req) {
        return donDao.trouver(Validation.id(req.getParameter("donId") != null ? req.getParameter("donId") : req.getParameter("id")))
                .orElseThrow(() -> MetierException.introuvable("Don"));
    }

    /** Le don demande, seulement s'il est destine a l'utilisateur connecte. */
    private Don monDon(HttpServletRequest req) {
        Don don = chargerDon(req);
        if (!don.estDestineA(moi(req))) throw MetierException.interdit("Ce don ne vous est pas destiné.");
        return don;
    }
}
