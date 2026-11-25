package tn.ghaith.web.filter;

import jakarta.servlet.*;
import tn.ghaith.dao.JpaUtil;

import java.io.IOException;

/**
 * Filtre n°1 : ouvre un EntityManager au debut de chaque requete et le ferme a la fin
 * (meme en cas d'erreur). Les JSP peuvent ainsi parcourir les relations (don.donateur.nom...).
 */
public class JpaFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain) throws IOException, ServletException {
        JpaUtil.ouvrir();
        try {
            chain.doFilter(req, resp);
        } finally {
            JpaUtil.liberer();
        }
    }
}
