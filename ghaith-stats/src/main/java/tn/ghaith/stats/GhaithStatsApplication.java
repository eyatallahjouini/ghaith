package tn.ghaith.stats;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Service B de Ghaith : un micro-service Spring Boot independant de l'application web.
 * Il lit la meme base PostgreSQL, en lecture seule, et expose des statistiques en JSON
 * sur http://localhost:8081/api/stats/...
 */
@SpringBootApplication
public class GhaithStatsApplication {

    public static void main(String[] args) {
        SpringApplication.run(GhaithStatsApplication.class, args);
    }
}
