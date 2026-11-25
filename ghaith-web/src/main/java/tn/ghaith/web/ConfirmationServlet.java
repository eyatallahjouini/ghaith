package tn.ghaith.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.ghaith.dao.MissionDao;
import tn.ghaith.model.Don;
import tn.ghaith.model.Mission;
import tn.ghaith.service.DonService;
import tn.ghaith.service.MetierException;

import java.io.IOException;

/**
 * Page publique ouverte en scannant le QR code du benevole (/confirmation?code=...).
 * Le beneficiaire confirme la reception, ou signale un probleme. Le code ne sert qu'une fois.
 */
@WebServlet(name = "ConfirmationServlet", urlPatterns = "/confirmation")
public class ConfirmationServlet extends BaseServlet {

    private final MissionDao missionDao = new MissionDao();
    private final DonService donService = new DonService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String code = req.getParameter("code");
        Mission m = code == null ? null : missionDao.parQrToken(code).orElse(null);
        if (m == null) throw new MetierException("Ce QR code n'est pas reconnu.", 404);
        req.setAttribute("mission", m);
        req.setAttribute("don", m.getDon());
        req.setAttribute("code", code);
        req.setAttribute("csrf", jetonCsrf(req.getSession()));
        vue(req, resp, "confirmation");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        verifierCsrf(req);
        boolean recu = "recu".equals(req.getParameter("reponse"));
        try {
            Don don = donService.confirmerParQr(req.getParameter("code"), recu, req.getParameter("commentaire"));
            req.setAttribute("don", don);
            req.setAttribute("recu", recu);
            vue(req, resp, "confirmation-merci");
        } catch (MetierException e) {
            erreur(req, e.getMessage());
            rediriger(req, resp, "/confirmation?code=" + java.net.URLEncoder.encode(
                    req.getParameter("code") == null ? "" : req.getParameter("code"), java.nio.charset.StandardCharsets.UTF_8));
        }
    }
}
