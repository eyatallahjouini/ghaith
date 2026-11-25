package tn.ghaith.web.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.ghaith.dao.DonDao;
import tn.ghaith.model.*;
import tn.ghaith.service.DonService;
import tn.ghaith.service.MetierException;
import tn.ghaith.service.Validation;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Ressource REST complete /api/dons (JSON), securisee par ApiAuthFilter.
 *
 *  GET    /api/dons                liste (filtres ?statut=VALIDE&ville=Tunis)   200
 *  GET    /api/dons/{id}           un don                                       200 / 404
 *  POST   /api/dons                creation                                     201 + en-tete Location
 *  PUT    /api/dons/{id}           modification                                 200
 *  DELETE /api/dons/{id}           suppression                                  204
 *
 * Erreurs : {"erreur": "...", "statut": 400|401|403|404|409}
 * Les regles metier sont celles de DonService (les memes que pour le site web).
 */
@WebServlet(name = "DonApiServlet", urlPatterns = {"/api/dons", "/api/dons/*"})
public class DonApiServlet extends HttpServlet {

    private static final ObjectMapper JSON = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(SerializationFeature.INDENT_OUTPUT);

    private final DonDao donDao = new DonDao();
    private final DonService donService = new DonService();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            super.service(req, resp);
        } catch (MetierException e) {
            ecrireErreur(resp, e.getCodeHttp(), e.getMessage());
        } catch (JsonProcessingException e) {
            ecrireErreur(resp, 400, "JSON invalide : " + e.getOriginalMessage());
        } catch (RuntimeException | jakarta.servlet.ServletException e) {
            log("Erreur API", e);
            ecrireErreur(resp, 500, "Erreur interne du serveur");
        }
    }

    // ------------------------------------------------------------------ GET

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Utilisateur moi = moi(req);
        Long id = idDansChemin(req);
        if (id == null) {
            StatutDon statut = Validation.enumerationOptionnelle(StatutDon.class, req.getParameter("statut"));
            if (req.getParameter("statut") != null && !req.getParameter("statut").isBlank() && statut == null) {
                throw new MetierException("Statut inconnu : " + req.getParameter("statut"));
            }
            List<DonDto> dons = donDao.lister(statut, req.getParameter("ville")).stream()
                    .filter(d -> peutVoir(moi, d))
                    .map(DonDto::de)
                    .collect(Collectors.toList());
            ecrire(resp, 200, dons);
            return;
        }
        Don don = charger(id);
        if (!peutVoir(moi, don)) throw MetierException.interdit("Ce don n'est pas visible pour vous.");
        ecrire(resp, 200, DonDto.de(don));
    }

    // ------------------------------------------------------------------ POST

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (idDansChemin(req) != null) throw new MetierException("POST se fait sur /api/dons (sans identifiant).", 405);
        Don don = lireCorps(req);
        donService.declarer(moi(req), don, null);
        resp.setHeader("Location", req.getContextPath() + "/api/dons/" + don.getId());
        ecrire(resp, 201, DonDto.de(don));
    }

    // ------------------------------------------------------------------ PUT

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = idDansChemin(req);
        if (id == null) throw new MetierException("Précisez l'identifiant : PUT /api/dons/{id}", 405);
        Don don = charger(id);
        Don valeurs = lireCorps(req);
        donService.modifier(moi(req), don, valeurs);
        ecrire(resp, 200, DonDto.de(don));
    }

    // ------------------------------------------------------------------ DELETE

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = idDansChemin(req);
        if (id == null) throw new MetierException("Précisez l'identifiant : DELETE /api/dons/{id}", 405);
        donService.supprimer(moi(req), charger(id));
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    // ------------------------------------------------------------------ Outils

    private static Utilisateur moi(HttpServletRequest req) {
        return (Utilisateur) req.getAttribute("moi");
    }

    /** Un admin voit tout ; un utilisateur voit ses dons, ceux qu'il transporte et les dons valides. */
    private static boolean peutVoir(Utilisateur moi, Don d) {
        if (moi.isAdmin() || d.getStatut() == StatutDon.VALIDE) return true;
        if (d.getDonateur().getId().equals(moi.getId())) return true;
        return d.getMissions().stream().anyMatch(m -> m.getTransporteur().getId().equals(moi.getId()));
    }

    private Don charger(Long id) {
        return donDao.trouver(id).orElseThrow(() -> MetierException.introuvable("Don n°" + id));
    }

    /** /api/dons/12 -> 12 ; /api/dons -> null */
    private static Long idDansChemin(HttpServletRequest req) {
        String info = req.getPathInfo();
        if (info == null || info.equals("/")) return null;
        Long id = Validation.id(info.substring(1));
        if (id == null) throw new MetierException("Identifiant invalide : " + info.substring(1), 404);
        return id;
    }

    private Don lireCorps(HttpServletRequest req) throws IOException {
        JsonNode n = JSON.readTree(req.getInputStream());
        if (n == null || !n.isObject()) throw new MetierException("Le corps doit être un objet JSON.");
        Don d = new Don();
        d.setTitre(texte(n, "titre"));
        d.setDescription(texte(n, "description"));
        d.setCategorie(Validation.enumeration(CategorieDon.class, texte(n, "categorie"), "categorie"));
        d.setQuantite(texte(n, "quantite"));
        String vm = texte(n, "vehiculeMinimum");
        d.setVehiculeMinimum(vm == null ? TypeVehicule.VOITURE : Validation.enumeration(TypeVehicule.class, vm, "vehiculeMinimum"));
        d.setAdresseRecuperation(texte(n, "adresseRecuperation"));
        d.setVille(texte(n, "ville"));
        d.setTelephoneContact(texte(n, "telephoneContact"));
        String limite = texte(n, "dateLimite");
        if (limite != null) {
            try {
                d.setDateLimite(LocalDate.parse(limite));
            } catch (DateTimeParseException e) {
                throw new MetierException("dateLimite doit être au format AAAA-MM-JJ.");
            }
        }
        return d;
    }

    private static String texte(JsonNode n, String champ) {
        JsonNode v = n.get(champ);
        return v == null || v.isNull() ? null : v.asText();
    }

    private static void ecrire(HttpServletResponse resp, int statut, Object corps) throws IOException {
        resp.setStatus(statut);
        JSON.writeValue(resp.getWriter(), corps);
    }

    private static void ecrireErreur(HttpServletResponse resp, int statut, String message) throws IOException {
        if (resp.isCommitted()) return;
        resp.resetBuffer();
        resp.setContentType("application/json;charset=UTF-8");
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("erreur", message);
        corps.put("statut", statut);
        ecrire(resp, statut, corps);
    }
}
