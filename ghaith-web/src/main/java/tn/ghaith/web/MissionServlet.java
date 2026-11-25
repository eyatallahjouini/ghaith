package tn.ghaith.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.ghaith.dao.DonDao;
import tn.ghaith.dao.MissionDao;
import tn.ghaith.dao.VehiculeDao;
import tn.ghaith.model.*;
import tn.ghaith.service.DonService;
import tn.ghaith.service.MetierException;
import tn.ghaith.service.QrCodeUtil;
import tn.ghaith.service.Validation;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Espace benevole transporteur :
 *  GET  /missions                 dons disponibles + mes missions
 *  POST /missions/accepter        accepter un don valide
 *  GET  /missions/detail?id=      suivi de la mission (etapes, QR code)
 *  POST /missions/recuperation    photo de recuperation  -> RECUPERE + QR code
 *  POST /missions/livraison       photo de livraison     -> LIVRE
 *  POST /missions/abandonner      -> le don redevient VALIDE
 *  POST /missions/nouveau-qr      regenerer un QR expire
 *  GET  /missions/qr?id=          image PNG du QR code
 */
@WebServlet(name = "MissionServlet", urlPatterns = {"/missions", "/missions/*"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class MissionServlet extends BaseServlet {

    private final DonDao donDao = new DonDao();
    private final MissionDao missionDao = new MissionDao();
    private final VehiculeDao vehiculeDao = new VehiculeDao();
    private final DonService donService = new DonService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getPathInfo() == null ? "/" : req.getPathInfo();
        Utilisateur moi = moi(req);
        switch (action) {
            case "/": {
                String ville = req.getParameter("ville");
                List<Mission> missions = missionDao.parTransporteur(moi.getId());
                req.setAttribute("ville", ville);
                req.setAttribute("disponibles", donDao.disponiblesPour(moi.getId(), ville));
                req.setAttribute("enCours", missions.stream().filter(m -> m.getStatut() == StatutMission.EN_COURS).collect(Collectors.toList()));
                req.setAttribute("terminees", missions.stream().filter(m -> m.getStatut() != StatutMission.EN_COURS).collect(Collectors.toList()));
                req.setAttribute("vehicules", vehiculeDao.actifsDe(moi.getId()));
                vue(req, resp, "missions/liste");
                break;
            }
            case "/detail": {
                Mission m = chargerMission(req);
                if (!m.getTransporteur().getId().equals(moi.getId()) && !moi.isAdmin()) {
                    throw MetierException.interdit("Cette mission n'est pas la vôtre.");
                }
                req.setAttribute("mission", m);
                req.setAttribute("don", m.getDon());
                req.setAttribute("lienConfirmation", lienConfirmation(req, m));
                vue(req, resp, "missions/detail");
                break;
            }
            case "/qr": {
                Mission m = chargerMission(req);
                if (!m.getTransporteur().getId().equals(moi.getId()) && !moi.isAdmin()) {
                    throw MetierException.interdit("Cette mission n'est pas la vôtre.");
                }
                if (m.getQrToken() == null) {
                    introuvable(resp);
                    return;
                }
                resp.setContentType("image/png");
                resp.setHeader("Cache-Control", "no-store");
                resp.getOutputStream().write(QrCodeUtil.png(lienConfirmation(req, m), 320));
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
            case "/accepter": {
                Don don = donDao.trouver(Validation.id(req.getParameter("donId")))
                        .orElseThrow(() -> MetierException.introuvable("Don"));
                Vehicule v = vehiculeDao.trouver(Validation.id(req.getParameter("vehiculeId"))).orElse(null);
                Mission m = donService.accepterMission(moi, don, v);
                succes(req, "Mission acceptée ! Appelez le donateur au " + don.getTelephoneContact() + " pour convenir du passage.");
                rediriger(req, resp, "/missions/detail?id=" + m.getId());
                break;
            }
            case "/recuperation": {
                Mission m = chargerMission(req);
                donService.confirmerRecuperation(moi, m, lirePhoto(req, "photo", TypePhoto.RECUPERATION));
                succes(req, "Récupération enregistrée. Le QR code de livraison est prêt.");
                rediriger(req, resp, "/missions/detail?id=" + m.getId());
                break;
            }
            case "/livraison": {
                Mission m = chargerMission(req);
                donService.confirmerLivraison(moi, m, lirePhoto(req, "photo", TypePhoto.LIVRAISON));
                succes(req, "Livraison enregistrée. Faites scanner le QR code par le bénéficiaire.");
                rediriger(req, resp, "/missions/detail?id=" + m.getId());
                break;
            }
            case "/abandonner": {
                Mission m = chargerMission(req);
                donService.abandonnerMission(moi, m, req.getParameter("raison"));
                succes(req, "Mission abandonnée. Le don est de nouveau proposé aux autres bénévoles.");
                rediriger(req, resp, "/missions");
                break;
            }
            case "/nouveau-qr": {
                Mission m = chargerMission(req);
                donService.regenererQr(moi, m);
                succes(req, "Nouveau QR code généré (valable " + DonService.QR_VALIDITE_HEURES + " h).");
                rediriger(req, resp, "/missions/detail?id=" + m.getId());
                break;
            }
            default:
                introuvable(resp);
        }
    }

    private Mission chargerMission(HttpServletRequest req) {
        return missionDao.trouver(Validation.id(req.getParameter("id")))
                .orElseThrow(() -> MetierException.introuvable("Mission"));
    }

    /**
     * Adresse encodee dans le QR code. On reprend l'hote utilise par le navigateur :
     * pour scanner avec un telephone, ouvrir le site via l'adresse IP du PC (ex : http://192.168.1.10:8080/ghaith).
     */
    static String lienConfirmation(HttpServletRequest req, Mission m) {
        if (m.getQrToken() == null) return null;
        String port = (req.getServerPort() == 80 || req.getServerPort() == 443) ? "" : ":" + req.getServerPort();
        return req.getScheme() + "://" + req.getServerName() + port + req.getContextPath()
                + "/confirmation?code=" + m.getQrToken();
    }
}
