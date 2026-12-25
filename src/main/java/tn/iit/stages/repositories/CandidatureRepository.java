package tn.iit.stages.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entites.Candidature;
import tn.iit.stages.entites.OffreStage;
import tn.iit.stages.entites.StatutCandidature;
import tn.iit.stages.entites.Etudiant;

/**
 * Repository Spring Data JPA pour l'entité {@link Candidature}.
 */
public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    boolean existsByEtudiantAndOffre(Etudiant etudiant, OffreStage offre);

    List<Candidature> findByEtudiantId(Long etudiantId);

    boolean existsByOffre(OffreStage offre);
    long countByStatut(StatutCandidature statut);
}
