package tn.iit.stages.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entites.Enseignant;

/**
 * Repository Spring Data JPA pour l'entité {@link Enseignant}.
 */
public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    List<Enseignant> findBySpecialite(String specialite);
}
