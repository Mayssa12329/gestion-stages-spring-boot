package tn.iit.stages.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entites.Utilisateur;

/**
 * Repository Spring Data JPA pour la classe mère {@link Utilisateur}.
 *
 * <p>Utilisé notamment par l'authentification : recherche d'un acteur
 * (Administrateur, Enseignant, Étudiant) par son email.</p>
 */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);
}
