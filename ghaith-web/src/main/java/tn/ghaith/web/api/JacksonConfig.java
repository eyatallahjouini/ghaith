package tn.ghaith.web.api;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.ws.rs.ext.ContextResolver;
import jakarta.ws.rs.ext.Provider;

/**
 * Fournit a Jersey l'ObjectMapper Jackson a utiliser pour lire et ecrire le JSON :
 *  - dates java.time en texte ISO ("2026-11-28T10:30:00") et non en tableau de nombres ;
 *  - champs inconnus ignores (un client qui envoie un champ en trop ne provoque pas d'erreur) ;
 *  - JSON indente (plus lisible dans Postman).
 */
@Provider
public class JacksonConfig implements ContextResolver<ObjectMapper> {

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(SerializationFeature.INDENT_OUTPUT);

    @Override
    public ObjectMapper getContext(Class<?> type) {
        return mapper;
    }
}
