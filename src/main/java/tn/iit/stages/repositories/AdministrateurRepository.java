package tn.iit.stages.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entites.Administrateur;

/**
 * Repository Spring Data JPA pour l'entité {@link Administrateur}.
 */
public interface AdministrateurRepository extends JpaRepository<Administrateur, Long> {
}
