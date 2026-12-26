package tn.iit.stages.controllers;

import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.stages.dto.DemandeAuthentification;
import tn.iit.stages.dto.ReponseAuthentification;
import tn.iit.stages.dto.ReponseProfil;
import tn.iit.stages.entites.Utilisateur;
import tn.iit.stages.exceptions.RegleMetierException;
import tn.iit.stages.repositories.UtilisateurRepository;
import tn.iit.stages.securite.JwtService;
import tn.iit.stages.services.AuthentificationService;

/**
 * Point d'entrée d'authentification : renvoie un jeton JWT (mode stateless).
 *
 * <ul>
 *   <li>{@code POST /auth/login} (public) — avec {@code {"email":"...","motDePasse":"..."}}
 *       renvoie {@code {"token":"...","role":"...","id":...,"nomComplet":"...","email":"..."}}.</li>
 *   <li>{@code GET /auth/profil} (protégé) — renvoie l'identité complète de l'appelant.</li>
 * </ul>
 */
@RestController
@RequestMapping("/auth")
public class AuthentificationController {

    private final AuthentificationService authentificationService;
    private final JwtService jwtService;
    private final UtilisateurRepository utilisateurRepository;

    public AuthentificationController(AuthentificationService authentificationService,
                                      JwtService jwtService,
                                      UtilisateurRepository utilisateurRepository) {
        this.authentificationService = authentificationService;
        this.jwtService = jwtService;
        this.utilisateurRepository = utilisateurRepository;
    }

    /** Connexion : vérifie les identifiants et délivre un jeton JWT. */
    @PostMapping("/login")
    public ReponseAuthentification connecter(@Valid @RequestBody DemandeAuthentification demande) {
        Utilisateur utilisateur = authentificationService.authentifier(demande.email(), demande.motDePasse());
        return new ReponseAuthentification(
                jwtService.genererToken(utilisateur),
                utilisateur.getRole(),
                utilisateur.getId(),
                utilisateur.getNomComplet(),
                utilisateur.getEmail());
    }

    /** Profil de l'appelant : lit l'identité placée dans le contexte par le filtre JWT. */
    @GetMapping("/profil")
    public ReponseProfil profil(Authentication authentification) {
        String role = authentification.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        return utilisateurRepository.findByEmail(authentification.getName())
                .map(u -> new ReponseProfil(u.getId(), u.getNomComplet(), u.getEmail(), role))
                .orElseGet(() -> new ReponseProfil(null, authentification.getName(), authentification.getName(), role));
    }

    /** Identifiants invalides lors de la connexion → 401 Unauthorized. */
    @ExceptionHandler(RegleMetierException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> gererEchecAuthentification(RegleMetierException exception) {
        return Map.of("erreur", exception.getMessage());
    }
}
