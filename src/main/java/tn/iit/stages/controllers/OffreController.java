package tn.iit.stages.controllers;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import tn.iit.stages.securite.AutorisationService;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.services.OffreApiService;

@RestController
@RequestMapping("/api")
public class OffreController {
    private final OffreApiService service;
    private final AutorisationService autorisation;

    public OffreController(OffreApiService service, AutorisationService autorisation) {
        this.service = service; this.autorisation = autorisation;
    }

    @GetMapping("/offres")
    public List<OffreResponse> offres(Authentication auth) {
        return service.offres();
    }

    @GetMapping("/offres/{id}")
    public OffreResponse offre(@PathVariable Long id, Authentication auth) {
        return service.offre(id);
    }

    @PostMapping("/offres")
    @ResponseStatus(HttpStatus.CREATED)
    public OffreResponse creer(@Valid @RequestBody OffreRequest r, Authentication auth) { autorisation.admin(auth);
        return service.creer(r);
    }

    @PutMapping("/offres/{id}")
    public OffreResponse modifier(@PathVariable Long id, @Valid @RequestBody OffreRequest r, Authentication auth) { autorisation.admin(auth);
        return service.modifier(id, r);
    }

    @PatchMapping("/offres/{id}/fermeture")
    public OffreResponse fermer(@PathVariable Long id, Authentication auth) { autorisation.admin(auth);
        return service.fermer(id);
    }

    @DeleteMapping("/offres/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id, Authentication auth) { autorisation.admin(auth);
        service.supprimer(id);
    }

    @GetMapping("/candidatures")
    public List<CandidatureResponse> candidatures(@RequestParam(required = false) Long etudiantId, Authentication auth) { if (etudiantId != null) autorisation.ownOrAdmin(auth, etudiantId); else autorisation.admin(auth);
        return service.candidatures(etudiantId);
    }

    @PostMapping("/candidatures")
    @ResponseStatus(HttpStatus.CREATED)
    public CandidatureResponse postuler(@Valid @RequestBody CandidatureRequest r, Authentication auth) { autorisation.ownOrAdmin(auth, r.etudiantId());
        return service.postuler(r);
    }

    @PatchMapping("/candidatures/{id}/validation")
    public StageResponse valider(@PathVariable Long id, Authentication auth) { autorisation.admin(auth);
        return service.valider(id);
    }

    @PatchMapping("/candidatures/{id}/refus")
    public CandidatureResponse refuser(@PathVariable Long id, Authentication auth) { autorisation.admin(auth);
        return service.refuser(id);
    }
}
