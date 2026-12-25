package tn.iit.stages.controllers;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.services.SuiviApiService;

@RestController
@RequestMapping("/api")
public class SuiviController {
    private final SuiviApiService service;

    public SuiviController(SuiviApiService service) {
        this.service = service;
    }

    // Réunions
    @GetMapping("/stages/{stageId}/reunions")
    public List<ReunionResponse> reunions(@PathVariable Long stageId) {
        return service.reunions(stageId);
    }

    @PostMapping("/stages/{stageId}/reunions")
    @ResponseStatus(HttpStatus.CREATED)
    public ReunionResponse ajouter(@PathVariable Long stageId, @Valid @RequestBody ReunionRequest r) {
        return service.ajouterReunion(stageId, r);
    }

    @PutMapping("/reunions/{id}")
    public ReunionResponse modifier(@PathVariable Long id, @Valid @RequestBody ReunionRequest r) {
        return service.modifierReunion(id, r);
    }

    @DeleteMapping("/reunions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerReunion(@PathVariable Long id) {
        service.supprimerReunion(id);
    }

    // Observations et recommandations
    @GetMapping("/stages/{stageId}/observations")
    public List<ObservationResponse> observations(@PathVariable Long stageId) {
        return service.observations(stageId);
    }

    @PostMapping("/stages/{stageId}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationResponse ajouter(@PathVariable Long stageId, @Valid @RequestBody ObservationRequest r) {
        return service.ajouterObservation(stageId, r);
    }

    @PutMapping("/observations/{id}")
    public ObservationResponse modifier(@PathVariable Long id, @Valid @RequestBody ObservationRequest r) {
        return service.modifierObservation(id, r);
    }

    @DeleteMapping("/observations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerObservation(@PathVariable Long id) {
        service.supprimerObservation(id);
    }

    @PostMapping("/observations/{id}/recommandations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationResponse recommander(@PathVariable Long id, @Valid @RequestBody RecommandationRequest r) {
        return service.recommander(id, r);
    }

    @DeleteMapping("/observations/{observationId}/recommandations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerRecommandation(@PathVariable Long observationId, @PathVariable Long id) {
        service.supprimerRecommandation(observationId, id);
    }

    // Avancements
    @GetMapping("/stages/{stageId}/avancements")
    public List<AvancementResponse> avancements(@PathVariable Long stageId) {
        return service.avancements(stageId);
    }

    @PostMapping("/stages/{stageId}/avancements")
    @ResponseStatus(HttpStatus.CREATED)
    public AvancementResponse ajouter(@PathVariable Long stageId, @Valid @RequestBody AvancementRequest r) {
        return service.ajouterAvancement(stageId, r);
    }

    @PutMapping("/avancements/{id}")
    public AvancementResponse modifier(@PathVariable Long id, @Valid @RequestBody AvancementRequest r) {
        return service.modifierAvancement(id, r);
    }

    @DeleteMapping("/avancements/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerAvancement(@PathVariable Long id) {
        service.supprimerAvancement(id);
    }

    // Livrables
    @GetMapping("/stages/{stageId}/livrables")
    public List<LivrableResponse> livrables(@PathVariable Long stageId) {
        return service.livrables(stageId);
    }

    @PostMapping("/stages/{stageId}/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableResponse ajouter(@PathVariable Long stageId, @Valid @RequestBody LivrableRequest r) {
        return service.ajouterLivrable(stageId, r);
    }

    @PutMapping("/livrables/{id}")
    public LivrableResponse modifier(@PathVariable Long id, @Valid @RequestBody LivrableRequest r) {
        return service.modifierLivrable(id, r);
    }

    @DeleteMapping("/livrables/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerLivrable(@PathVariable Long id) {
        service.supprimerLivrable(id);
    }

    // Étapes
    @GetMapping("/stages/{stageId}/etapes")
    public List<EtapeResponse> etapes(@PathVariable Long stageId) {
        return service.etapes(stageId);
    }

    @PostMapping("/stages/{stageId}/etapes")
    @ResponseStatus(HttpStatus.CREATED)
    public EtapeResponse ajouter(@PathVariable Long stageId, @Valid @RequestBody EtapeRequest r) {
        return service.ajouterEtape(stageId, r);
    }

    @PutMapping("/etapes/{id}")
    public EtapeResponse modifier(@PathVariable Long id, @Valid @RequestBody EtapeRequest r) {
        return service.modifierEtape(id, r);
    }

    @PatchMapping("/etapes/{id}/validation")
    public EtapeResponse valider(@PathVariable Long id) {
        return service.validerEtape(id);
    }

    @DeleteMapping("/etapes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEtape(@PathVariable Long id) {
        service.supprimerEtape(id);
    }
}
