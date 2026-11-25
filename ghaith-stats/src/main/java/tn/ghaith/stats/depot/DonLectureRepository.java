package tn.ghaith.stats.depot;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import tn.ghaith.stats.modele.DonLecture;

import java.util.Collection;
import java.util.List;

/**
 * Depot Spring Data en lecture seule : on etend Repository (et non JpaRepository)
 * pour n'exposer AUCUNE methode save / delete.
 */
public interface DonLectureRepository extends Repository<DonLecture, Long> {

    long count();

    long countByStatut(String statut);

    long countByStatutIn(Collection<String> statuts);

    /** Nombre de dons par statut : chaque ligne = [statut, nombre]. */
    @Query("SELECT d.statut, COUNT(d) FROM DonLecture d GROUP BY d.statut")
    List<Object[]> compterParStatut();
}
