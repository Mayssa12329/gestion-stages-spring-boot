package tn.iit.stages.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entites.Etudiant;
import tn.iit.stages.entites.Utilisateur;
import tn.iit.stages.exceptions.RegleMetierException;
import tn.iit.stages.repositories.UtilisateurRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test d'intégration de l'authentification métier « S'authentifier ».
 *
 * <p>Vérifie que le mot de passe est bien contrôlé via le hachage BCrypt et
 * qu'un échec renvoie une {@link RegleMetierException}. Chaque test s'exécute
 * dans une transaction annulée à la fin (rollback).</p>
 */
@SpringBootTest
@Transactional
class AuthentificationServiceTest {

    private static final String EMAIL = "auth.test@iit.tn";
    private static final String MOT_DE_PASSE = "secret";

    @Autowired private AuthentificationService authentificationService;
    @Autowired private UtilisateurRepository utilisateurRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private void creerUtilisateur() {
        // Le mot de passe est stocké haché (comme en production).
        utilisateurRepository.save(new Etudiant("Ben Ali", "Mayssa", EMAIL,
                passwordEncoder.encode(MOT_DE_PASSE), "GL", "3A"));
    }

    @Test
    @DisplayName("S'authentifier : email + mot de passe corrects -> utilisateur renvoyé (email insensible à la casse)")
    void authentifieUnUtilisateurAvecBcrypt() {
        creerUtilisateur();

        Utilisateur utilisateur = authentificationService.authentifier(EMAIL.toUpperCase(), MOT_DE_PASSE);

        assertThat(utilisateur.getEmail()).isEqualTo(EMAIL);
        assertThat(utilisateur.getRole()).isEqualTo("ETUDIANT");
    }

    @Test
    @DisplayName("S'authentifier : mot de passe erroné -> RegleMetierException")
    void refuseUnMotDePasseIncorrect() {
        creerUtilisateur();

        assertThatThrownBy(() -> authentificationService.authentifier(EMAIL, "mauvais"))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("incorrect");
    }

    @Test
    @DisplayName("S'authentifier : email inconnu -> RegleMetierException")
    void refuseUnEmailInconnu() {
        assertThatThrownBy(() -> authentificationService.authentifier("inconnu@iit.tn", MOT_DE_PASSE))
                .isInstanceOf(RegleMetierException.class);
    }
}
