package tn.iit.stages.controllers;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.services.AdministrateurService;
import tn.iit.stages.services.StageApiService;

@RestController
@RequestMapping("/api/stages")
public class StageController {
    private final StageApiService service;

    public StageController(StageApiService service) {
        this.service = service;
    }

    @GetMapping
    public List<StageResponse> stages(@RequestParam(required = false) Long etudiantId) {
        return service.stages(etudiantId);
    }

    @GetMapping("/statistiques")
    public AdministrateurService.StatistiquesStages statistiques() {
        return service.statistiques();
    }

    @GetMapping("/{id}")
    public StageResponse stage(@PathVariable Long id) {
        return service.stage(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StageResponse creer(@Valid @RequestBody StageRequest r) {
        return service.creer(r);
    }

    @PutMapping("/{id}")
    public StageResponse modifier(@PathVariable Long id, @Valid @RequestBody StageRequest r) {
        return service.modifier(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @PutMapping("/{id}/encadrant")
    public StageResponse affecter(@PathVariable Long id, @Valid @RequestBody EncadrantRequest r) {
        return service.affecter(id, r.enseignantId());
    }

    @PatchMapping("/{id}/statut")
    public StageResponse statut(@PathVariable Long id, @Valid @RequestBody StatutStageRequest r) {
        return service.changerStatut(id, r.statut());
    }
}
