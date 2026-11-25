package tn.ghaith.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import tn.ghaith.model.Photo;
import tn.ghaith.model.TypePhoto;
import tn.ghaith.model.Utilisateur;
import tn.ghaith.service.MetierException;

import java.io.IOException;
import java.io.InputStream;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

/** Outils communs a toutes les servlets de pages (vues JSP, messages, CSRF, upload). */
public abstract class BaseServlet extends HttpServlet {

    public static final long TAILLE_MAX_PHOTO = 5L * 1024 * 1024; // 5 Mo
    private static final Set<String> TYPES_IMAGES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");
    private static final SecureRandom ALEA = new SecureRandom();

    /**
     * Gestion centrale des erreurs metier : apres un POST on revient sur la page precedente
     * avec le message en rouge ; sur un GET on affiche la page d'erreur avec le bon code HTTP.
     */
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            super.service(req, resp);
        } catch (MetierException e) {
            if (resp.isCommitted()) throw e;
            if ("POST".equals(req.getMethod()) && e.getCodeHttp() != 404) {
                erreur(req, e.getMessage());
                String retour = req.getHeader("Referer");
                resp.sendRedirect(retour != null && estDuSite(req, retour) ? retour : req.getContextPath() + "/");
            } else {
                req.setAttribute("messageErreur", e.getMessage());
                resp.setStatus(e.getCodeHttp());
                vue(req, resp, "erreur");
            }
        }
    }

    private static boolean estDuSite(HttpServletRequest req, String url) {
        String base = req.getScheme() + "://" + req.getServerName();
        return url.startsWith(base);
    }

    /** L'utilisateur connecte (entite JPA chargee par AuthFilter), ou null. */
    protected Utilisateur moi(HttpServletRequest req) {
        return (Utilisateur) req.getAttribute("moi");
    }

    /** Affiche /WEB-INF/jsp/{page}.jsp : les JSP sont cachees dans WEB-INF, on passe toujours par une servlet (MVC). */
    protected void vue(HttpServletRequest req, HttpServletResponse resp, String page) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/" + page + ".jsp").forward(req, resp);
    }

    /** Redirection apres un POST (motif Post/Redirect/Get : F5 ne renvoie pas le formulaire). */
    protected void rediriger(HttpServletRequest req, HttpServletResponse resp, String chemin) throws IOException {
        resp.sendRedirect(req.getContextPath() + chemin);
    }

    protected void succes(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashSucces", message);
    }

    protected void erreur(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashErreur", message);
    }

    protected void introuvable(HttpServletResponse resp) throws IOException {
        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    // ---------------------------------------------------------------- CSRF

    /** Jeton anti-CSRF stocke en session et recopie dans chaque formulaire (champ cache "csrf"). */
    public static String jetonCsrf(HttpSession session) {
        String jeton = (String) session.getAttribute("csrf");
        if (jeton == null) {
            byte[] b = new byte[24];
            ALEA.nextBytes(b);
            jeton = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
            session.setAttribute("csrf", jeton);
        }
        return jeton;
    }

    /** A appeler au debut de chaque doPost : un site pirate ne connait pas le jeton. */
    protected void verifierCsrf(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        String attendu = session == null ? null : (String) session.getAttribute("csrf");
        String recu = req.getParameter("csrf");
        if (attendu == null || !attendu.equals(recu)) {
            throw new MetierException("Formulaire expiré, rechargez la page et recommencez.", 403);
        }
    }

    // ---------------------------------------------------------------- Upload de photos

    /** Lit un fichier image envoye par un formulaire multipart. Retourne null si aucun fichier. */
    protected Photo lirePhoto(HttpServletRequest req, String champ, TypePhoto type) throws IOException, ServletException {
        Part part = req.getPart(champ);
        if (part == null || part.getSize() == 0) return null;
        if (part.getSize() > TAILLE_MAX_PHOTO) throw new MetierException("La photo dépasse 5 Mo.");
        String contentType = part.getContentType() == null ? "" : part.getContentType().toLowerCase();
        if (!TYPES_IMAGES.contains(contentType)) {
            throw new MetierException("Format d'image non accepté (JPEG, PNG, WEBP ou GIF).");
        }
        byte[] donnees;
        try (InputStream in = part.getInputStream()) {
            donnees = in.readAllBytes();
        }
        String nom = part.getSubmittedFileName();
        if (nom != null && nom.length() > 150) nom = nom.substring(nom.length() - 150);
        return new Photo(type, nom, contentType, donnees);
    }
}
