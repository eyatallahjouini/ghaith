package tn.ghaith.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.ghaith.dao.PhotoDao;
import tn.ghaith.model.Photo;
import tn.ghaith.model.TypePhoto;
import tn.ghaith.service.Validation;

import java.io.IOException;
import java.util.Optional;

/**
 * Sert les images stockees en base (reserve aux utilisateurs connectes, via AuthFilter).
 *  /photo?id=12        une photo precise
 *  /photo/don?id=5     la premiere photo du don 5 (vignette des listes)
 */
@WebServlet(name = "PhotoServlet", urlPatterns = {"/photo", "/photo/*"})
public class PhotoServlet extends BaseServlet {

    private final PhotoDao photoDao = new PhotoDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = Validation.id(req.getParameter("id"));
        Optional<Photo> photo = "/don".equals(req.getPathInfo())
                ? photoDao.premiere(id, TypePhoto.DON)
                : photoDao.trouver(id);
        if (photo.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/assets/img/sans-photo.svg");
            return;
        }
        envoyer(resp, photo.get());
    }

    static void envoyer(HttpServletResponse resp, Photo p) throws IOException {
        resp.setContentType(p.getContentType());
        resp.setHeader("Cache-Control", "private, max-age=3600");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setContentLength(p.getDonnees().length);
        resp.getOutputStream().write(p.getDonnees());
    }
}
