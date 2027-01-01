package tn.ghaith.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.ghaith.dao.BeneficiaireDao;
import tn.ghaith.dao.DonDao;
import tn.ghaith.dao.PhotoDao;
import tn.ghaith.model.Beneficiaire;
import tn.ghaith.model.Don;
import tn.ghaith.model.Photo;
import tn.ghaith.service.DonService;
import tn.ghaith.service.MetierException;
import tn.ghaith.service.Validation;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Espace du beneficiaire qui n'a PAS de compte : tout passe par le jeton secret de son lien.
 *  GET  /beneficiaire?t=JETON              ses dons et leur avancement
 *  GET  /beneficiaire/photo?t=JETON&id=    photo d'un de ses dons
 *  GET  /beneficiaire/qr?t=JETON&id=       QR code de livraison d'un de ses dons
 *  POST /beneficiaire/litige               signaler un probleme sur un don livre
 */
@WebServlet(name = "BeneficiaireServlet", urlPatterns = {"/beneficiaire", "/beneficiaire/*"})
public class BeneficiaireServlet extends BaseServlet {

    private final BeneficiaireDao beneficiaireDao = new BeneficiaireDao();
    private final DonDao donDao = new DonDao();
    private final PhotoDao photoDao = new PhotoDao();
    private final DonService donService = new DonService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Beneficiaire b = chargerParJeton(req);
        if ("/photo".equals(req.getPathInfo())) {
            Photo p = photoDao.trouver(Validation.id(req.getParameter("id"))).orElse(null);
            boolean aLui = p != null && p.getDon().getBeneficiaire() != null
                    && p.getDon().getBeneficiaire().getId().equals(b.getId());
            if (!aLui) {
                introuvable(resp);
                return;
            }
            PhotoServlet.envoyer(resp, p);
            return;
        }
        if ("/qr".equals(req.getPathInfo())) {
            Don don = donDao.trouver(Validation.id(req.getParameter("id"))).orElse(null);
            if (don == null || don.getBeneficiaire() == null || !don.getBeneficiaire().getId().equals(b.getId())) {
                introuvable(resp);
                return;
            }
            MissionServlet.envoyerQr(req, resp, don);
            return;
        }
        req.setAttribute("beneficiaire", b);
        req.setAttribute("dons", donDao.parTokenBeneficiaire(b.getToken()));
        req.setAttribute("csrf", jetonCsrf(req.getSession()));
        vue(req, resp, "beneficiaire");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        verifierCsrf(req);
        Beneficiaire b = chargerParJeton(req);
        Don don = donDao.trouver(Validation.id(req.getParameter("donId")))
                .orElseThrow(() -> MetierException.introuvable("Don"));
        donService.signalerLitige(b, don, req.getParameter("description"));
        succes(req, "Votre signalement a été transmis à l'équipe Ghaith.");
        rediriger(req, resp, "/beneficiaire?t=" + URLEncoder.encode(b.getToken(), StandardCharsets.UTF_8));
    }

    private Beneficiaire chargerParJeton(HttpServletRequest req) {
        return beneficiaireDao.parToken(req.getParameter("t"))
                .orElseThrow(() -> new MetierException("Ce lien n'est pas valide. Demandez un nouveau lien à votre association.", 404));
    }
}
