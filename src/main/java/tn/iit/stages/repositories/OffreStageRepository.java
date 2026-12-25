package tn.iit.stages.repositories;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.stages.entites.OffreStage;
import tn.iit.stages.entites.StatutOffre;

/**
 * Repository Spring Data JPA pour l'entité {@link OffreStage}.
 *
 * <p>Illustre les trois moyens de personnalisation des requêtes :
 * <ul>
 *   <li>les <em>query methods</em> dérivées du nom de la méthode ;</li>
 *   <li>une requête <em>JPQL</em> explicite via {@link Query}.</li>
 * </ul></p>
 */
public interface OffreStageRepository extends JpaRepository<OffreStage, Long> {

    // Query method : offres ouvertes et dont la date limite n'est pas dépassée
    List<OffreStage> findByStatutAndDateLimiteGreaterThanEqual(StatutOffre statut, LocalDate date);

    List<OffreStage> findByEntrepriseId(Long entrepriseId);

    // Requête JPQL personnalisée sur une association
    @Query("select o from OffreStage o where o.entreprise.nom = :nom")
    List<OffreStage> findByNomEntreprise(@Param("nom") String nom);
}
