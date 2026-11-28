package tn.ghaith.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tn.ghaith.dao.UtilisateurDao;
import tn.ghaith.model.Utilisateur;
import tn.ghaith.service.UtilisateurService;
import tn.ghaith.web.UtilisateurSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

/**
 * Filtre n°3 : securite de l'API REST /api/* (services JAX-RS Jersey, voir web/api/ApiRest).
 * Il s'execute AVANT Jersey : une requete non authentifiee n'atteint jamais la ressource.
 * Deux facons de s'authentifier :
 *  - la session du navigateur (si on est deja connecte sur le site) ;
 *  - l'en-tete HTTP "Authorization: Basic base64(email:motdepasse)" (utilise par Postman).
 * Sans authentification : 401 en JSON (pas de redirection vers une page HTML).
 */
public class ApiAuthFilter implements Filter {

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private final UtilisateurService utilisateurService = new UtilisateurService();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        Optional<Utilisateur> moi = parSession(req).or(() -> parBasic(req));
        if (moi.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.setHeader("WWW-Authenticate", "Basic realm=\"Ghaith API\", charset=\"UTF-8\"");
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"erreur\":\"Authentification requise (session ou HTTP Basic)\",\"statut\":401}");
            return;
        }
        req.setAttribute("moi", moi.get());
        chain.doFilter(req, resp);
    }

    private Optional<Utilisateur> parSession(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return Optional.empty();
        UtilisateurSession us = (UtilisateurSession) session.getAttribute("utilisateur");
        if (us == null) return Optional.empty();
        return utilisateurDao.trouver(us.getId()).filter(Utilisateur::isActif);
    }

    private Optional<Utilisateur> parBasic(HttpServletRequest req) {
        String entete = req.getHeader("Authorization");
        if (entete == null || !entete.regionMatches(true, 0, "Basic ", 0, 6)) return Optional.empty();
        try {
            String decode = new String(Base64.getDecoder().decode(entete.substring(6).trim()), StandardCharsets.UTF_8);
            int i = decode.indexOf(':');
            if (i < 0) return Optional.empty();
            return utilisateurService.authentifier(decode.substring(0, i), decode.substring(i + 1));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
