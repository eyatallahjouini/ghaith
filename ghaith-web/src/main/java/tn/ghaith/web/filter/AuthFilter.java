package tn.ghaith.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tn.ghaith.dao.NotificationDao;
import tn.ghaith.dao.UtilisateurDao;
import tn.ghaith.model.Utilisateur;
import tn.ghaith.web.BaseServlet;
import tn.ghaith.web.UtilisateurSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Filtre n°2 : controle d'acces des pages.
 * - pages publiques : accueil, connexion, inscription, lien beneficiaire, confirmation par QR, ressources statiques
 * - /admin/*        : profil ADMIN obligatoire (sinon erreur 403)
 * - tout le reste   : il faut etre connecte (sinon redirection vers /login)
 * L'API /api/* a son propre filtre (ApiAuthFilter) qui repond en JSON.
 */
public class AuthFilter implements Filter {

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private final NotificationDao notificationDao = new NotificationDao();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String chemin = req.getRequestURI().substring(req.getContextPath().length());

        if (chemin.startsWith("/api/")) { // gere par ApiAuthFilter
            chain.doFilter(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        UtilisateurSession us = session == null ? null : (UtilisateurSession) session.getAttribute("utilisateur");

        // Recharger l'utilisateur complet (et verifier qu'il n'a pas ete desactive entre-temps)
        if (us != null) {
            Utilisateur moi = utilisateurDao.trouver(us.getId()).orElse(null);
            if (moi == null || !moi.isActif()) {
                session.invalidate();
                us = null;
            } else {
                req.setAttribute("moi", moi);
                req.setAttribute("nbNotifs", notificationDao.nonLues(moi.getId()));
            }
        }
        if (req.getSession(false) != null) {
            req.setAttribute("csrf", BaseServlet.jetonCsrf(req.getSession()));
        }

        if (chemin.startsWith("/assets/")) { // le navigateur revérifie le fichier avant de réutiliser sa copie
            resp.setHeader("Cache-Control", "no-cache");
        }
        if (estPublic(chemin)) {
            chain.doFilter(req, resp);
            return;
        }
        if (us == null) {
            String retour = chemin + (req.getQueryString() == null ? "" : "?" + req.getQueryString());
            resp.sendRedirect(req.getContextPath() + "/login?retour=" + URLEncoder.encode(retour, StandardCharsets.UTF_8));
            return;
        }
        if (chemin.startsWith("/admin") && !us.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Réservé à l'administrateur");
            return;
        }
        chain.doFilter(req, resp);
    }

    private static boolean estPublic(String chemin) {
        return chemin.isEmpty() || chemin.equals("/")
                || chemin.equals("/login") || chemin.equals("/inscription")
                || chemin.startsWith("/beneficiaire") || chemin.startsWith("/confirmation")
                || chemin.startsWith("/assets/") || chemin.equals("/favicon.ico")
                || chemin.startsWith("/WEB-INF/jsp/erreur");
    }
}
