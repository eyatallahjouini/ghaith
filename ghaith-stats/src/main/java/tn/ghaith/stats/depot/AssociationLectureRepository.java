package tn.ghaith.stats.depot;

import org.springframework.data.repository.Repository;
import tn.ghaith.stats.modele.AssociationLecture;

import java.util.List;

public interface AssociationLectureRepository extends Repository<AssociationLecture, Long> {

    List<AssociationLecture> findAllByOrderByNomAsc();

    long countByActiveTrue();
}
