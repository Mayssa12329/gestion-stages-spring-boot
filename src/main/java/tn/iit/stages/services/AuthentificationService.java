package tn.iit.stages.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entites.Utilisateur;
import tn.iit.stages.exceptions.RegleMetierException;
import tn.iit.stages.repositories.UtilisateurRepository;

import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;
import static tn.iit.stages.exceptions.RegleMetierException.verifier;

/**
 * Service d'authentification des acteurs de la plateforme.
 *
 * <p>Cas d'utilisation « S'authentifier » (commun à l'Administrateur,
 * l'Enseignant encadrant et l'Étudiant stagiaire) : recherche de l'utilisateur
 * par email, puis vérification du mot de passe via
 * {@link Utilisateur#sAuthentifier(String, String)}.</p>
 */
@Service
@Transactional(readOnly = true)
public class AuthentificationService {

    private static final String MESSAGE_ECHEC = "Email ou mot de passe incorrect";

    private final UtilisateurRepository utilisateurRepository;

    public AuthentificationService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    /**
     * Authentifie un utilisateur — quel que soit son rôle — à partir de son email et de son mot de passe.
     *
     * @return l'utilisateur authentifié ; son rôle est accessible via {@link Utilisateur#getRole()}.
     * @throws RegleMetierException si l'email est inconnu ou le mot de passe erroné.
     */
    public Utilisateur authentifier(String email, String motDePasse) {
        String identifiant = obligatoire(email, "email").toLowerCase();
        Utilisateur utilisateur = utilisateurRepository.findByEmail(identifiant)
                .orElseThrow(() -> new RegleMetierException(MESSAGE_ECHEC));
        verifier(utilisateur.sAuthentifier(identifiant, motDePasse), MESSAGE_ECHEC);
        return utilisateur;
    }
}
