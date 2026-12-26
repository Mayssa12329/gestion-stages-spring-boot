package tn.iit.stages.controllers;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import tn.iit.stages.securite.AutorisationService;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.services.AdministrateurService;
import tn.iit.stages.services.StageApiService;

@RestController
@RequestMapping("/api/stages")
public class StageController {
    private final StageApiService service;
    private final AutorisationService autorisation;

    public StageController(StageApiService service, AutorisationService autorisation) {
        this.service = service; this.autorisation = autorisation;
    }

    @GetMapping
    public List<StageResponse> stages(@RequestParam(required = false) Long etudiantId,
                                      @RequestParam(required = false) Long enseignantId,
                                      Authentication auth) {
        if (etudiantId != null) {
            autorisation.ownOrAdmin(auth, etudiantId);
            return service.stages(etudiantId);
        }
        if (enseignantId != null) {
            autorisation.ownOrAdmin(auth, enseignantId);
            return service.stagesParEncadrant(enseignantId);
        }
        autorisation.admin(auth);
        return service.stages(null);
    }

    @GetMapping("/statistiques")
    public AdministrateurService.StatistiquesStages statistiques(Authentication auth) { autorisation.admin(auth);
        return service.statistiques();
    }

    @GetMapping("/{id}")
    public StageResponse stage(@PathVariable Long id, Authentication auth) { autorisation.stageRead(auth, id);
        return service.stage(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StageResponse creer(@Valid @RequestBody StageRequest r, Authentication auth) { autorisation.admin(auth);
        return service.creer(r);
    }

    @PutMapping("/{id}")
    public StageResponse modifier(@PathVariable Long id, @Valid @RequestBody StageRequest r, Authentication auth) { autorisation.admin(auth);
        return service.modifier(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id, Authentication auth) { autorisation.admin(auth);
        service.supprimer(id);
    }

    @PutMapping("/{id}/encadrant")
    public StageResponse affecter(@PathVariable Long id, @Valid @RequestBody EncadrantRequest r, Authentication auth) { autorisation.admin(auth);
        return service.affecter(id, r.enseignantId());
    }

    @PatchMapping("/{id}/statut")
    public StageResponse statut(@PathVariable Long id, @Valid @RequestBody StatutStageRequest r, Authentication auth) { autorisation.admin(auth);
        return service.changerStatut(id, r.statut());
    }
}
