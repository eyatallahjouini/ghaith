package tn.ghaith.stats.depot;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import tn.ghaith.stats.modele.MissionLecture;

import java.time.LocalDateTime;
import java.util.List;

public interface MissionLectureRepository extends Repository<MissionLecture, Long> {

    /**
     * Classement des benevoles par nombre de livraisons confirmees.
     * Jointures mission -> transporteur et mission -> don. Ligne = [id, prenom, nom, gouvernorat, nombre].
     */
    @Query("SELECT u.id, u.prenom, u.nom, u.gouvernorat, COUNT(m) " +
           "FROM MissionLecture m JOIN m.transporteur u JOIN m.don d " +
           "WHERE d.statut = 'CONFIRME' " +
           "GROUP BY u.id, u.prenom, u.nom, u.gouvernorat " +
           "ORDER BY COUNT(m) DESC, u.nom ASC")
    List<Object[]> topTransporteurs(Pageable page);

    /**
     * Livraisons confirmees par association et par mois depuis une date.
     * Ligne = [associationId, annee, mois, nombre].
     */
    @Query("SELECT a.id, YEAR(m.dateConfirmation), MONTH(m.dateConfirmation), COUNT(m) " +
           "FROM MissionLecture m JOIN m.don d JOIN d.association a " +
           "WHERE d.statut = 'CONFIRME' AND m.dateConfirmation >= :depuis " +
           "GROUP BY a.id, YEAR(m.dateConfirmation), MONTH(m.dateConfirmation)")
    List<Object[]> livraisonsParAssociationEtMois(@Param("depuis") LocalDateTime depuis);

    @Query("SELECT COUNT(DISTINCT m.transporteur.id) FROM MissionLecture m WHERE m.don.statut = 'CONFIRME'")
    long compterBenevolesAyantLivre();

    /** Pour le delai moyen : [date de creation du don, date de confirmation]. */
    @Query("SELECT d.dateCreation, m.dateConfirmation FROM MissionLecture m JOIN m.don d " +
           "WHERE d.statut = 'CONFIRME' AND m.dateConfirmation IS NOT NULL")
    List<Object[]> datesDonsConfirmes();
}
