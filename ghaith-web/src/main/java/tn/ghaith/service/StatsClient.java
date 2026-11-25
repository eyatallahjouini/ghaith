package tn.ghaith.service;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Client HTTP vers le service Spring Boot independant (ghaith-stats).
 * L'application web ne calcule pas les statistiques : elle les demande au service B.
 */
public class StatsClient {

    private static final ObjectMapper JSON = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    private final String baseUrl;

    public StatsClient() {
        String url = System.getenv("GHAITH_STATS_URL");
        this.baseUrl = url == null || url.isBlank() ? "http://localhost:8081" : url.replaceAll("/$", "");
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * Retourne le JSON de /api/stats/{chemin} converti en objets Java simples (List / Map),
     * directement utilisables dans les JSP ; null si le service est arrete.
     */
    public Object lire(String chemin) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/api/stats/" + chemin))
                    .timeout(Duration.ofSeconds(4))
                    .header("Accept", "application/json")
                    .GET().build();
            HttpResponse<String> rep = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (rep.statusCode() != 200) return null;
            return JSON.readValue(rep.body(), Object.class);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
