package tn.ghaith.web.api;

import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

/**
 * Point d'entree des services REST JAX-RS (implementation : Jersey 3.1).
 *
 * @ApplicationPath("/api") : toutes les ressources sont servies sous /ghaith/api/...
 * Au demarrage, Tomcat detecte cette classe (scan des annotations) et Jersey cree
 * automatiquement sa servlet pour /api/*. Pas de web.xml a ecrire.
 *
 * ResourceConfig est la classe "Application" de JAX-RS, version Jersey : on y liste
 * les ressources (@Path) et les "providers" (conversion JSON, gestion des erreurs).
 *
 * Les filtres web.xml s'appliquent avant Jersey : JpaFilter (EntityManager) puis
 * ApiAuthFilter (authentification HTTP Basic ou session, sinon 401).
 */
@ApplicationPath("/api")
public class ApiRest extends ResourceConfig {

    public ApiRest() {
        register(DonRessource.class);                    // la ressource /api/dons
        register(JacksonConfig.class);                   // reglages JSON (dates lisibles...)
        register(JacksonFeature.withoutExceptionMappers()); // JSON <-> objets Java avec Jackson
        register(MetierExceptionMapper.class);           // MetierException -> 400/403/404/409 en JSON
        register(ErreurApiMapper.class);                 // autres erreurs (JSON mal forme, 404, 405...) en JSON
    }
}
