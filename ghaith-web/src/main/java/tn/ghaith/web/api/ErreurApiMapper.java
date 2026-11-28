package tn.ghaith.web.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Toutes les autres erreurs de l'API, toujours au meme format JSON {"erreur", "statut"} :
 *  - JSON mal forme dans le corps de la requete          -> 400
 *  - erreurs JAX-RS (chemin inconnu 404, methode 405...) -> leur code
 *  - bug inattendu                                        -> 500 (detail ecrit dans le journal de Tomcat)
 * Les MetierException ont leur propre mapper (Jersey choisit le plus precis).
 */
@Provider
public class ErreurApiMapper implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(ErreurApiMapper.class.getName());

    @Override
    public Response toResponse(Exception e) {
        if (e instanceof JsonProcessingException) {
            return MetierExceptionMapper.erreur(400, "JSON invalide : " + ((JsonProcessingException) e).getOriginalMessage());
        }
        if (e instanceof WebApplicationException) {
            int statut = ((WebApplicationException) e).getResponse().getStatus();
            return MetierExceptionMapper.erreur(statut, e.getMessage());
        }
        LOG.log(Level.SEVERE, "Erreur API", e);
        return MetierExceptionMapper.erreur(500, "Erreur interne du serveur");
    }
}
