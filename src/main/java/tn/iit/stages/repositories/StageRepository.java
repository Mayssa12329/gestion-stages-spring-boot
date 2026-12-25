package tn.iit.stages.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.stages.entites.Stage;
import tn.iit.stages.entites.StatutStage;
import tn.iit.stages.entites.Etudiant;

/**
 * Repository Spring Data JPA pour l'entité {@link Stage}.
 */
public interface StageRepository extends JpaRepository<Stage, Long> {

    // Dernier stage de l'étudiant dont le statut n'est pas « annulé »
    Optional<Stage> findFirstByEtudiantAndStatutNotOrderByIdDesc(Etudiant etudiant, StatutStage statut);

    List<Stage> findByEncadrantId(Long enseignantId);

    List<Stage> findByEtudiantId(Long etudiantId);
    boolean existsByEtudiantAndStatutNotIn(Etudiant etudiant, Collection<StatutStage> statuts);

    long countByStatut(StatutStage statut);

    long countByEncadrantIsNullAndStatutIn(Collection<StatutStage> statuts);

    // Requête JPQL : stages sans encadrant et non clôturés
    @Query("select s from Stage s where s.encadrant is null and s.statut in :statuts")
    List<Stage> findSansEncadrant(@Param("statuts") Collection<StatutStage> statuts);
}
