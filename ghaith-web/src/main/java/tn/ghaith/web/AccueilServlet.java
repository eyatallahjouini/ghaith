package tn.ghaith.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.ghaith.dao.AssociationDao;
import tn.ghaith.dao.DonDao;
import tn.ghaith.dao.MissionDao;
import tn.ghaith.dao.NotificationDao;
import tn.ghaith.model.Mission;
import tn.ghaith.model.StatutDon;
import tn.ghaith.model.StatutMission;
import tn.ghaith.model.Utilisateur;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Page d'accueil : presentation publique, ou tableau de bord si l'utilisateur est connecte. */
@WebServlet(name = "AccueilServlet", urlPatterns = {"", "/accueil"})
public class AccueilServlet extends BaseServlet {

    private final DonDao donDao = new DonDao();
    private final MissionDao missionDao = new MissionDao();
    private final AssociationDao associationDao = new AssociationDao();
    private final NotificationDao notificationDao = new NotificationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur moi = moi(req);
        if (moi == null) {
            Map<StatutDon, Long> parStatut = donDao.compterParStatut();
            req.setAttribute("nbConfirmes", parStatut.get(StatutDon.CONFIRME));
            req.setAttribute("nbDisponibles", parStatut.get(StatutDon.VALIDE));
            req.setAttribute("nbAssociations", associationDao.actives().size());
            vue(req, resp, "accueil");
            return;
        }
        if (moi.isAdmin()) {
            rediriger(req, resp, "/admin");
            return;
        }
        List<Mission> missions = missionDao.parTransporteur(moi.getId());
        req.setAttribute("mesDons", donDao.parDonateur(moi.getId()).stream().limit(5).collect(Collectors.toList()));
        req.setAttribute("missionsEnCours", missions.stream()
                .filter(m -> m.getStatut() == StatutMission.EN_COURS).collect(Collectors.toList()));
        req.setAttribute("nbDisponibles", donDao.disponiblesPour(moi.getId(), moi.getGouvernorat()).size());
        req.setAttribute("aRecevoir", donDao.destinesA(moi.getId()).stream()
                .filter(d -> !d.getStatut().isFinal()).collect(Collectors.toList()));
        req.setAttribute("notifications", notificationDao.dernieres(moi.getId(), 5));
        vue(req, resp, "tableau-de-bord");
    }
}
