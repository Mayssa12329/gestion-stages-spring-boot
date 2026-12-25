package tn.iit.stages.controllers;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.services.OffreApiService;

@RestController
@RequestMapping("/api")
public class OffreController {
    private final OffreApiService service;

    public OffreController(OffreApiService service) {
        this.service = service;
    }

    @GetMapping("/offres")
    public List<OffreResponse> offres() {
        return service.offres();
    }

    @GetMapping("/offres/{id}")
    public OffreResponse offre(@PathVariable Long id) {
        return service.offre(id);
    }

    @PostMapping("/offres")
    @ResponseStatus(HttpStatus.CREATED)
    public OffreResponse creer(@Valid @RequestBody OffreRequest r) {
        return service.creer(r);
    }

    @PutMapping("/offres/{id}")
    public OffreResponse modifier(@PathVariable Long id, @Valid @RequestBody OffreRequest r) {
        return service.modifier(id, r);
    }

    @PatchMapping("/offres/{id}/fermeture")
    public OffreResponse fermer(@PathVariable Long id) {
        return service.fermer(id);
    }

    @DeleteMapping("/offres/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @GetMapping("/candidatures")
    public List<CandidatureResponse> candidatures(@RequestParam(required = false) Long etudiantId) {
        return service.candidatures(etudiantId);
    }

    @PostMapping("/candidatures")
    @ResponseStatus(HttpStatus.CREATED)
    public CandidatureResponse postuler(@Valid @RequestBody CandidatureRequest r) {
        return service.postuler(r);
    }

    @PatchMapping("/candidatures/{id}/validation")
    public StageResponse valider(@PathVariable Long id) {
        return service.valider(id);
    }

    @PatchMapping("/candidatures/{id}/refus")
    public CandidatureResponse refuser(@PathVariable Long id) {
        return service.refuser(id);
    }
}
