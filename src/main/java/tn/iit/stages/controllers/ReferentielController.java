package tn.iit.stages.controllers;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import tn.iit.stages.securite.AutorisationService;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.exceptions.RegleMetierException;
import tn.iit.stages.services.AuthentificationService;
import tn.iit.stages.services.ReferentielApiService;

@RestController
@RequestMapping("/api")
public class ReferentielController {
    private final ReferentielApiService service;
    private final AuthentificationService authentification;
    private final AutorisationService autorisation;

    public ReferentielController(ReferentielApiService service, AuthentificationService authentification, AutorisationService autorisation) {
        this.service = service;
        this.authentification = authentification;
        this.autorisation = autorisation;
    }

    /** Vérifie l'identité seulement : les autres endpoints ne sont pas protégés. */
    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest r) {
        try {
            return ResponseEntity.ok(LoginResponse.of(authentification.authentifier(r.email(), r.motDePasse())));
        } catch (RegleMetierException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage()));
        }
    }

    @GetMapping("/etudiants")
    public List<EtudiantResponse> etudiants(Authentication auth) { autorisation.admin(auth);
        return service.etudiants();
    }

    @GetMapping("/etudiants/{id}")
    public EtudiantResponse etudiant(@PathVariable Long id, Authentication auth) { autorisation.ownOrAdmin(auth, id);
        return service.etudiant(id);
    }

    @PostMapping("/etudiants")
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantResponse creer(@Valid @RequestBody EtudiantRequest r) {
        return service.creer(r);
    }

    @PutMapping("/etudiants/{id}")
    public EtudiantResponse modifier(@PathVariable Long id, @Valid @RequestBody EtudiantRequest r, Authentication auth) { autorisation.ownOrAdmin(auth, id);
        return service.modifier(id, r);
    }

    @DeleteMapping("/etudiants/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEtudiant(@PathVariable Long id, Authentication auth) { autorisation.admin(auth);
        service.supprimerEtudiant(id);
    }

    @GetMapping("/enseignants")
    public List<EnseignantResponse> enseignants(Authentication auth) { autorisation.admin(auth);
        return service.enseignants();
    }

    @GetMapping("/enseignants/{id}")
    public EnseignantResponse enseignant(@PathVariable Long id, Authentication auth) { autorisation.ownOrAdmin(auth, id);
        return service.enseignant(id);
    }

    @GetMapping("/enseignants/{id}/etudiants")
    public List<EtudiantResponse> etudiantsDe(@PathVariable Long id, Authentication auth) { autorisation.ownOrAdmin(auth, id);
        return service.etudiantsDe(id);
    }

    @PostMapping("/enseignants")
    @ResponseStatus(HttpStatus.CREATED)
    public EnseignantResponse creer(@Valid @RequestBody EnseignantRequest r, Authentication auth) { autorisation.admin(auth);
        return service.creer(r);
    }

    @PutMapping("/enseignants/{id}")
    public EnseignantResponse modifier(@PathVariable Long id, @Valid @RequestBody EnseignantRequest r, Authentication auth) { autorisation.ownOrAdmin(auth, id);
        return service.modifier(id, r);
    }

    @DeleteMapping("/enseignants/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEnseignant(@PathVariable Long id, Authentication auth) { autorisation.admin(auth);
        service.supprimerEnseignant(id);
    }

    @GetMapping("/entreprises")
    public List<EntrepriseResponse> entreprises(Authentication auth) { autorisation.admin(auth);
        return service.entreprises();
    }

    @GetMapping("/entreprises/{id}")
    public EntrepriseResponse entreprise(@PathVariable Long id, Authentication auth) { autorisation.admin(auth);
        return service.entreprise(id);
    }

    @PostMapping("/entreprises")
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseResponse creer(@Valid @RequestBody EntrepriseRequest r, Authentication auth) { autorisation.admin(auth);
        return service.creer(r);
    }

    @PutMapping("/entreprises/{id}")
    public EntrepriseResponse modifier(@PathVariable Long id, @Valid @RequestBody EntrepriseRequest r, Authentication auth) { autorisation.admin(auth);
        return service.modifier(id, r);
    }

    @DeleteMapping("/entreprises/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEntreprise(@PathVariable Long id, Authentication auth) { autorisation.admin(auth);
        service.supprimerEntreprise(id);
    }
}
