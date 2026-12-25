package tn.iit.stages.controleurs;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.stages.dto.DemandeAuthentification;
import tn.iit.stages.dto.ReponseAuthentification;
import tn.iit.stages.entites.Utilisateur;
import tn.iit.stages.securite.JwtService;
import tn.iit.stages.services.AuthentificationService;

/**
 * Point d'entrée d'authentification : renvoie un jeton JWT (mode stateless).
 *
 * <p>Exemple : {@code POST /auth/login} avec
 * {@code {"email":"...","motDePasse":"..."}} renvoie {@code {"token":"...","role":"..."}}.</p>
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

    @PostMapping("/login")
    public ReponseAuthentification connecter(@RequestBody DemandeAuthentification demande) {
        Utilisateur utilisateur = authentificationService.authentifier(demande.email(), demande.motDePasse());
        return new ReponseAuthentification(jwtService.genererToken(utilisateur), utilisateur.getRole());
    }
}
