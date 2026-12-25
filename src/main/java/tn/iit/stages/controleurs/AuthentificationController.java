package tn.iit.stages.controleurs;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.stages.dto.DemandeAuthentification;
import tn.iit.stages.dto.ReponseAuthentification;
import tn.iit.stages.dto.ReponseProfil;
import tn.iit.stages.entites.Utilisateur;
import tn.iit.stages.securite.JwtService;
import tn.iit.stages.services.AuthentificationService;

/**
 * Point d'entrée d'authentification : renvoie un jeton JWT (mode stateless).
 *
 * <ul>
 *   <li>{@code POST /auth/login} (public) — avec {@code {"email":"...","motDePasse":"..."}}
 *       renvoie {@code {"token":"...","role":"..."}}.</li>
 *   <li>{@code GET /auth/profil} (protégé) — renvoie l'email et le rôle issus du jeton
 *       {@code Authorization: Bearer <token>}.</li>
 * </ul>
 */
@RestController
@RequestMapping("/auth")
public class AuthentificationController {

    private final AuthentificationService authentificationService;
    private final JwtService jwtService;

    public AuthentificationController(AuthentificationService authentificationService, JwtService jwtService) {
        this.authentificationService = authentificationService;
        this.jwtService = jwtService;
    }

    /** Connexion : vérifie les identifiants et délivre un jeton JWT. */
    @PostMapping("/login")
    public ReponseAuthentification connecter(@Valid @RequestBody DemandeAuthentification demande) {
        Utilisateur utilisateur = authentificationService.authentifier(demande.email(), demande.motDePasse());
        return new ReponseAuthentification(jwtService.genererToken(utilisateur), utilisateur.getRole());
    }

    /** Profil de l'appelant : lit l'identité placée dans le contexte par le filtre JWT. */
    @GetMapping("/profil")
    public ReponseProfil profil(Authentication authentification) {
        String role = authentification.getAuthorities().iterator().next().getAuthority();
        return new ReponseProfil(authentification.getName(), role.replace("ROLE_", ""));
    }
}
