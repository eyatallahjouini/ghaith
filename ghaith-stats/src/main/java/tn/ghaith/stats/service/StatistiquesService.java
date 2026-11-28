package tn.ghaith.stats.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.ghaith.stats.depot.AssociationLectureRepository;
import tn.ghaith.stats.depot.DonLectureRepository;
import tn.ghaith.stats.depot.MissionLectureRepository;
import tn.ghaith.stats.modele.AssociationLecture;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;

/** Calcul des statistiques. readOnly = true : aucune ecriture possible dans ces transactions. */
@Service
@Transactional(readOnly = true)
public class StatistiquesService {

    /** Ordre d'affichage et libelles des statuts (le service B ne depend pas du code de l'appli web). */
    private static final Map<String, String> LIBELLES = new LinkedHashMap<>();
    static {
        LIBELLES.put("PROPOSE", "Proposé");
        LIBELLES.put("VALIDE", "Validé");
        LIBELLES.put("AFFECTE", "Affecté");
        LIBELLES.put("RECUPERE", "Récupéré");
        LIBELLES.put("LIVRE", "Livré");
        LIBELLES.put("CONFIRME", "Confirmé");
        LIBELLES.put("LITIGE", "Litige");
        LIBELLES.put("REFUSE", "Refusé");
        LIBELLES.put("EXPIRE", "Expiré");
    }

    private final DonLectureRepository dons;
    private final MissionLectureRepository missions;
    private final AssociationLectureRepository associations;

    /** Injection par constructeur : Spring fournit les depots. */
    public StatistiquesService(DonLectureRepository dons, MissionLectureRepository missions,
                               AssociationLectureRepository associations) {
        this.dons = dons;
        this.missions = missions;
        this.associations = associations;
    }

    // ------------------------------------------------------------------ 1. Dons par statut

    public record StatutCompte(String statut, String libelle, long nombre) { }

    public List<StatutCompte> donsParStatut() {
        Map<String, Long> comptes = new HashMap<>();
        for (Object[] ligne : dons.compterParStatut()) {
            comptes.put((String) ligne[0], (Long) ligne[1]);
        }
        List<StatutCompte> resultat = new ArrayList<>();
        LIBELLES.forEach((code, libelle) -> resultat.add(new StatutCompte(code, libelle, comptes.getOrDefault(code, 0L))));
        return resultat;
    }

    // ------------------------------------------------------------------ 2. Top benevoles

    public record Transporteur(Long id, String nom, String gouvernorat, long livraisons) { }

    public List<Transporteur> topTransporteurs(int limite) {
        int n = Math.max(1, Math.min(limite, 50));
        List<Transporteur> resultat = new ArrayList<>();
        for (Object[] l : missions.topTransporteurs(PageRequest.of(0, n))) {
            resultat.add(new Transporteur((Long) l[0], l[1] + " " + l[2], (String) l[3], (Long) l[4]));
        }
        return resultat;
    }

    // ------------------------------------------------------------------ 3. Livres par association et par mois

    public record LigneAssociation(Long id, String nom, String ville, List<Long> parMois, long total) { }

    public record LivraisonsParMois(List<String> mois, List<LigneAssociation> associations) { }

    /** Tableau croise : une ligne par association, une colonne par mois (les mois vides valent 0). */
    public LivraisonsParMois livraisonsParAssociation(int nbMois) {
        int n = Math.max(1, Math.min(nbMois, 24));
        YearMonth fin = YearMonth.now();
        YearMonth debut = fin.minusMonths(n - 1L);

        List<YearMonth> colonnes = new ArrayList<>();
        for (YearMonth m = debut; !m.isAfter(fin); m = m.plusMonths(1)) colonnes.add(m);

        // (associationId, mois) -> nombre
        Map<Long, Map<YearMonth, Long>> comptes = new HashMap<>();
        for (Object[] l : missions.livraisonsParAssociationEtMois(debut.atDay(1).atStartOfDay())) {
            Long assoc = (Long) l[0];
            YearMonth mois = YearMonth.of(((Number) l[1]).intValue(), ((Number) l[2]).intValue());
            comptes.computeIfAbsent(assoc, k -> new HashMap<>()).put(mois, ((Number) l[3]).longValue());
        }

        List<LigneAssociation> lignes = new ArrayList<>();
        for (AssociationLecture a : associations.findAllByOrderByNomAsc()) {
            Map<YearMonth, Long> c = comptes.getOrDefault(a.getId(), Map.of());
            if (!a.isActive() && c.isEmpty()) continue;
            List<Long> parMois = new ArrayList<>();
            long total = 0;
            for (YearMonth m : colonnes) {
                long v = c.getOrDefault(m, 0L);
                parMois.add(v);
                total += v;
            }
            lignes.add(new LigneAssociation(a.getId(), a.getNom(), a.getVille(), parMois, total));
        }
        lignes.sort(Comparator.comparingLong(LigneAssociation::total).reversed());

        List<String> libellesMois = new ArrayList<>();
        colonnes.forEach(m -> libellesMois.add(m.toString())); // format 2026-11
        return new LivraisonsParMois(libellesMois, lignes);
    }

    // ------------------------------------------------------------------ 4. Resume

    public record Resume(long totalDons, long donsConfirmes, long tauxConfirmation, long benevolesActifs,
                         long associationsActives, long delaiMoyenHeures, LocalDate calculeLe) { }

    public Resume resume() {
        long total = dons.count();
        long confirmes = dons.countByStatut("CONFIRME");
        long termines = dons.countByStatutIn(List.of("CONFIRME", "REFUSE", "EXPIRE"));
        long taux = termines == 0 ? 0 : Math.round(confirmes * 100.0 / termines);

        long totalHeures = 0;
        List<Object[]> dates = missions.datesDonsConfirmes();
        for (Object[] l : dates) {
            totalHeures += Duration.between((LocalDateTime) l[0], (LocalDateTime) l[1]).toHours();
        }
        long delai = dates.isEmpty() ? 0 : totalHeures / dates.size();

        return new Resume(total, confirmes, taux, missions.compterBenevolesAyantLivre(),
                associations.countByActiveTrue(), delai, LocalDate.now());
    }
}
