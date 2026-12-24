package tn.iit.stages.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entites.Entreprise;

/**
 * Repository Spring Data JPA pour l'entité {@link Entreprise}.
 */
public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    List<Entreprise> findBySecteur(String secteur);
}
