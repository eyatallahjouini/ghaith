package tn.ghaith.web.api;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import tn.ghaith.service.MetierException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Transforme une regle metier non respectee (MetierException, lancee par DonService...)
 * en reponse HTTP JSON : {"erreur": "...", "statut": 409}.
 * Le code HTTP vient de l'exception : 400 saisie invalide, 403 interdit, 404 introuvable, 409 conflit.
 * Ainsi la ressource DonRessource n'a aucun try/catch : elle laisse remonter l'exception.
 */
@Provider
public class MetierExceptionMapper implements ExceptionMapper<MetierException> {

    @Override
    public Response toResponse(MetierException e) {
        return erreur(e.getCodeHttp(), e.getMessage());
    }

    /** Corps d'erreur commun a toute l'API. */
    static Response erreur(int statut, String message) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("erreur", message);
        corps.put("statut", statut);
        return Response.status(statut).type(MediaType.APPLICATION_JSON_TYPE.withCharset("UTF-8")).entity(corps).build();
    }
}
