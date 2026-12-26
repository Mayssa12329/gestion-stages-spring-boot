package tn.iit.stages.controllers.mvc;

import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.exceptions.RegleMetierException;
import tn.iit.stages.repositories.UtilisateurRepository;
import tn.iit.stages.services.OffreApiService;
import tn.iit.stages.services.StageApiService;
import tn.iit.stages.services.SuiviApiService;

@Controller
@RequestMapping("/etudiant")
public class EtudiantController {

    private final StageApiService stageApi;
    private final SuiviApiService suiviApi;
    private final UtilisateurRepository utilisateurRepository;
    private final OffreApiService offreApi;

    public EtudiantController(StageApiService stageApi, SuiviApiService suiviApi,
                              UtilisateurRepository utilisateurRepository, OffreApiService offreApi) {
        this.stageApi = stageApi;
        this.suiviApi = suiviApi;
        this.utilisateurRepository = utilisateurRepository;
        this.offreApi = offreApi;
    }

    private StageResponse stageActif(String userEmail) {
        return utilisateurRepository.findByEmail(userEmail)
                .map(u -> stageApi.stages(u.getId()))
                .filter(list -> !list.isEmpty())
                .map(list -> list.get(0))
                .orElse(null);
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(@RequestAttribute("userEmail") String userEmail, Model model) {
        StageResponse stage = stageActif(userEmail);
        model.addAttribute("stage", stage);
        if (stage != null) {
            var etapes = suiviApi.etapes(stage.id());
            model.addAttribute("etapes", etapes);
            model.addAttribute("validees", etapes.stream().filter(EtapeResponse::validee).count());
            model.addAttribute("enAttente", etapes.stream().filter(e -> !e.validee()).count());
            model.addAttribute("livrables", suiviApi.livrables(stage.id()));
            model.addAttribute("observations", suiviApi.observations(stage.id()));
            model.addAttribute("reunions", suiviApi.reunions(stage.id()));
        } else {
            model.addAttribute("etapes", Collections.emptyList());
            model.addAttribute("validees", 0L);
            model.addAttribute("enAttente", 0L);
            model.addAttribute("livrables", Collections.emptyList());
            model.addAttribute("observations", Collections.emptyList());
            model.addAttribute("reunions", Collections.emptyList());
        }
        return "etudiant/dashboard";
    }

    @GetMapping("/stage")
    public String stage(@RequestAttribute("userEmail") String userEmail, Model model) {
        model.addAttribute("stage", stageActif(userEmail));
        return "etudiant/stage";
    }

    private static final int TAILLE_PAGE = 5;

    private <T> List<T> paginer(List<T> liste, int page, Model model) {
        int totalItems = liste.size();
        int totalPages = (int) Math.ceil((double) totalItems / TAILLE_PAGE);
        int currentPage = Math.max(0, Math.min(page, Math.max(0, totalPages - 1)));
        int debut = currentPage * TAILLE_PAGE;
        int fin = Math.min(debut + TAILLE_PAGE, totalItems);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return debut >= totalItems ? Collections.emptyList() : liste.subList(debut, fin);
    }

    @GetMapping("/avancement")
    public String avancement(@RequestAttribute("userEmail") String userEmail,
                             @RequestParam(defaultValue = "0") int page, Model model) {
        StageResponse stage = stageActif(userEmail);
        model.addAttribute("stage", stage);
        var liste = stage != null ? suiviApi.avancements(stage.id()) : Collections.<AvancementResponse>emptyList();
        model.addAttribute("avancements", paginer(liste, page, model));
        return "etudiant/avancement";
    }

    @PostMapping("/avancement")
    public String declarerAvancement(@RequestParam Long stageId,
                                     @RequestParam String description,
                                     @RequestParam Integer pourcentage,
                                     RedirectAttributes ra) {
        try {
            suiviApi.ajouterAvancement(stageId, new AvancementRequest(description, pourcentage));
            ra.addFlashAttribute("succes", "Avancement déclaré avec succès !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/etudiant/avancement";
    }

    @GetMapping("/livrables")
    public String livrables(@RequestAttribute("userEmail") String userEmail,
                            @RequestParam(defaultValue = "0") int page, Model model) {
        StageResponse stage = stageActif(userEmail);
        model.addAttribute("stage", stage);
        var liste = stage != null ? suiviApi.livrables(stage.id()) : Collections.<LivrableResponse>emptyList();
        model.addAttribute("livrables", paginer(liste, page, model));
        return "etudiant/livrables";
    }

    @PostMapping("/livrables")
    public String deposerLivrable(@RequestParam Long stageId,
                                  @RequestParam String titre,
                                  @RequestParam String lien,
                                  RedirectAttributes ra) {
        try {
            suiviApi.ajouterLivrable(stageId, new LivrableRequest(titre, lien));
            ra.addFlashAttribute("succes", "Livrable déposé avec succès !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/etudiant/livrables";
    }

    @GetMapping("/observations")
    public String observations(@RequestAttribute("userEmail") String userEmail,
                               @RequestParam(defaultValue = "0") int page, Model model) {
        StageResponse stage = stageActif(userEmail);
        model.addAttribute("stage", stage);
        var liste = stage != null ? suiviApi.observations(stage.id()) : Collections.<ObservationResponse>emptyList();
        model.addAttribute("observations", paginer(liste, page, model));
        return "etudiant/observations";
    }

    @GetMapping("/offres")
    public String offres(@RequestAttribute("userEmail") String userEmail,
                         @RequestParam(defaultValue = "0") int page, Model model) {
        Long etudiantId = utilisateurRepository.findByEmail(userEmail)
                .map(u -> u.getId())
                .orElse(null);
        model.addAttribute("offres", paginer(offreApi.offres(), page, model));
        model.addAttribute("candidatures", etudiantId != null ? offreApi.candidatures(etudiantId) : Collections.emptyList());
        return "etudiant/offres";
    }

    @PostMapping("/offres/postuler")
    public String postuler(@RequestAttribute("userEmail") String userEmail,
                           @RequestParam Long offreId,
                           @RequestParam String lienCV,
                           RedirectAttributes ra) {
        try {
            Long etudiantId = utilisateurRepository.findByEmail(userEmail)
                    .map(u -> u.getId())
                    .orElseThrow(() -> new RegleMetierException("Étudiant introuvable"));
            offreApi.postuler(new CandidatureRequest(etudiantId, offreId, lienCV));
            ra.addFlashAttribute("succes", "Candidature envoyée avec succès !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/etudiant/offres";
    }
}
