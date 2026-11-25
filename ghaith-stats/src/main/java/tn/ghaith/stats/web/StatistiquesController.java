package tn.ghaith.stats.web;

import org.springframework.web.bind.annotation.*;
import tn.ghaith.stats.service.StatistiquesService;

import java.util.List;

/**
 * API REST en lecture seule (uniquement des GET).
 *  GET /api/stats/dons-par-statut
 *  GET /api/stats/top-transporteurs?limite=5
 *  GET /api/stats/livraisons-par-association?mois=12
 *  GET /api/stats/resume
 */
@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = "*", methods = RequestMethod.GET)
public class StatistiquesController {

    private final StatistiquesService service;

    public StatistiquesController(StatistiquesService service) {
        this.service = service;
    }

    @GetMapping("/dons-par-statut")
    public List<StatistiquesService.StatutCompte> donsParStatut() {
        return service.donsParStatut();
    }

    @GetMapping("/top-transporteurs")
    public List<StatistiquesService.Transporteur> topTransporteurs(@RequestParam(defaultValue = "5") int limite) {
        return service.topTransporteurs(limite);
    }

    @GetMapping("/livraisons-par-association")
    public StatistiquesService.LivraisonsParMois livraisonsParAssociation(@RequestParam(defaultValue = "12") int mois) {
        return service.livraisonsParAssociation(mois);
    }

    @GetMapping("/resume")
    public StatistiquesService.Resume resume() {
        return service.resume();
    }
}
