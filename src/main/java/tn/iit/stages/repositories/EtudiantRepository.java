package tn.iit.stages.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entites.Etudiant;

/**
 * Repository Spring Data JPA pour l'entité {@link Etudiant}.
 * L'implémentation est générée automatiquement au démarrage par Spring.
 */
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    Optional<Etudiant> findByEmail(String email);

    List<Etudiant> findByFiliere(String filiere);
}
