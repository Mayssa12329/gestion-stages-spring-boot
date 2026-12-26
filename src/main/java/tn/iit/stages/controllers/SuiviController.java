package tn.iit.stages.controllers;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.Authentication;
import tn.iit.stages.securite.AutorisationService;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.services.SuiviApiService;

@RestController
@RequestMapping("/api")
public class SuiviController {
    private final SuiviApiService service;
    private final AutorisationService autorisation;

    public SuiviController(SuiviApiService service, AutorisationService autorisation) {
        this.service = service; this.autorisation = autorisation;
    }

    // Réunions
    @GetMapping("/stages/{stageId}/reunions")
    public List<ReunionResponse> reunions(@PathVariable Long stageId, Authentication auth) { autorisation.stageRead(auth, stageId);
        return service.reunions(stageId);
    }

    @PostMapping("/stages/{stageId}/reunions")
    @ResponseStatus(HttpStatus.CREATED)
    public ReunionResponse ajouter(@PathVariable Long stageId, @Valid @RequestBody ReunionRequest r, Authentication auth) { autorisation.stageTeacher(auth, stageId);
        return service.ajouterReunion(stageId, r);
    }

    @PutMapping("/reunions/{id}")
    public ReunionResponse modifier(@PathVariable Long id, @Valid @RequestBody ReunionRequest r, Authentication auth) { autorisation.reunionTeacher(auth, id);
        return service.modifierReunion(id, r);
    }

    @DeleteMapping("/reunions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerReunion(@PathVariable Long id, Authentication auth) { autorisation.reunionTeacher(auth, id);
        service.supprimerReunion(id);
    }

    // Observations et recommandations
    @GetMapping("/stages/{stageId}/observations")
    public List<ObservationResponse> observations(@PathVariable Long stageId, Authentication auth) { autorisation.stageRead(auth, stageId);
        return service.observations(stageId);
    }

    @PostMapping("/stages/{stageId}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationResponse ajouter(@PathVariable Long stageId, @Valid @RequestBody ObservationRequest r, Authentication auth) { autorisation.stageTeacher(auth, stageId);
        return service.ajouterObservation(stageId, r);
    }

    @PutMapping("/observations/{id}")
    public ObservationResponse modifier(@PathVariable Long id, @Valid @RequestBody ObservationRequest r, Authentication auth) { autorisation.observationTeacher(auth, id);
        return service.modifierObservation(id, r);
    }

    @DeleteMapping("/observations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerObservation(@PathVariable Long id, Authentication auth) { autorisation.observationTeacher(auth, id);
        service.supprimerObservation(id);
    }

    @PostMapping("/observations/{id}/recommandations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationResponse recommander(@PathVariable Long id, @Valid @RequestBody RecommandationRequest r, Authentication auth) { autorisation.observationTeacher(auth, id);
        return service.recommander(id, r);
    }

    @DeleteMapping("/observations/{observationId}/recommandations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerRecommandation(@PathVariable Long observationId, @PathVariable Long id, Authentication auth) { autorisation.observationTeacher(auth, observationId);
        service.supprimerRecommandation(observationId, id);
    }

    // Avancements
    @GetMapping("/stages/{stageId}/avancements")
    public List<AvancementResponse> avancements(@PathVariable Long stageId, Authentication auth) { autorisation.stageRead(auth, stageId);
        return service.avancements(stageId);
    }

    @PostMapping("/stages/{stageId}/avancements")
    @ResponseStatus(HttpStatus.CREATED)
    public AvancementResponse ajouter(@PathVariable Long stageId, @Valid @RequestBody AvancementRequest r, Authentication auth) { autorisation.stageStudent(auth, stageId);
        return service.ajouterAvancement(stageId, r);
    }

    @PutMapping("/avancements/{id}")
    public AvancementResponse modifier(@PathVariable Long id, @Valid @RequestBody AvancementRequest r, Authentication auth) { autorisation.avancementStudent(auth, id);
        return service.modifierAvancement(id, r);
    }

    @DeleteMapping("/avancements/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerAvancement(@PathVariable Long id, Authentication auth) { autorisation.avancementStudent(auth, id);
        service.supprimerAvancement(id);
    }

    // Livrables
    @GetMapping("/stages/{stageId}/livrables")
    public List<LivrableResponse> livrables(@PathVariable Long stageId, Authentication auth) { autorisation.stageRead(auth, stageId);
        return service.livrables(stageId);
    }

    @PostMapping("/stages/{stageId}/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableResponse ajouter(@PathVariable Long stageId, @Valid @RequestBody LivrableRequest r, Authentication auth) { autorisation.stageStudent(auth, stageId);
        return service.ajouterLivrable(stageId, r);
    }

    @PostMapping(value = "/stages/{stageId}/livrables/fichier", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableResponse ajouterFichier(@PathVariable Long stageId,
                                           @RequestParam("titre") String titre,
                                           @RequestParam(value = "avancementId", required = false) Long avancementId,
                                           @RequestParam("fichier") MultipartFile fichier,
                                           Authentication auth) {
        autorisation.stageStudent(auth, stageId);
        return service.ajouterLivrableFichier(stageId, titre, avancementId, fichier);
    }

    @GetMapping("/livrables/{id}/telecharger")
    public ResponseEntity<Resource> telecharger(@PathVariable Long id, Authentication auth) {
        autorisation.livrableRead(auth, id);
        var f = service.telechargerLivrable(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(f.typeContenu()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(f.nomFichier()).build().toString())
                .body(f.resource());
    }

    @PutMapping("/livrables/{id}")
    public LivrableResponse modifier(@PathVariable Long id, @Valid @RequestBody LivrableRequest r, Authentication auth) { autorisation.livrableStudent(auth, id);
        return service.modifierLivrable(id, r);
    }

    @DeleteMapping("/livrables/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerLivrable(@PathVariable Long id, Authentication auth) { autorisation.livrableStudent(auth, id);
        service.supprimerLivrable(id);
    }

    // Étapes
    @GetMapping("/stages/{stageId}/etapes")
    public List<EtapeResponse> etapes(@PathVariable Long stageId, Authentication auth) { autorisation.stageRead(auth, stageId);
        return service.etapes(stageId);
    }

    @PostMapping("/stages/{stageId}/etapes")
    @ResponseStatus(HttpStatus.CREATED)
    public EtapeResponse ajouter(@PathVariable Long stageId, @Valid @RequestBody EtapeRequest r, Authentication auth) { autorisation.stageTeacher(auth, stageId);
        return service.ajouterEtape(stageId, r);
    }

    @PutMapping("/etapes/{id}")
    public EtapeResponse modifier(@PathVariable Long id, @Valid @RequestBody EtapeRequest r, Authentication auth) { autorisation.etapeTeacher(auth, id);
        return service.modifierEtape(id, r);
    }

    @PatchMapping("/etapes/{id}/validation")
    public EtapeResponse valider(@PathVariable Long id, Authentication auth) { autorisation.etapeTeacher(auth, id);
        return service.validerEtape(id);
    }

    @DeleteMapping("/etapes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEtape(@PathVariable Long id, Authentication auth) { autorisation.etapeTeacher(auth, id);
        service.supprimerEtape(id);
    }
}
