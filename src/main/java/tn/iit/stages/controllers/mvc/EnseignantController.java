package tn.iit.stages.controllers.mvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.entites.Utilisateur;
import tn.iit.stages.exceptions.RegleMetierException;
import tn.iit.stages.repositories.UtilisateurRepository;
import tn.iit.stages.services.StageApiService;
import tn.iit.stages.services.SuiviApiService;

@Controller
@RequestMapping("/enseignant")
public class EnseignantController {

    private final StageApiService stageApi;
    private final SuiviApiService suiviApi;
    private final UtilisateurRepository utilisateurRepository;

    public EnseignantController(StageApiService stageApi, SuiviApiService suiviApi,
                                UtilisateurRepository utilisateurRepository) {
        this.stageApi = stageApi;
        this.suiviApi = suiviApi;
        this.utilisateurRepository = utilisateurRepository;
    }

    private List<StageResponse> stagesAffectes(String userEmail) {
        Long profId = utilisateurRepository.findByEmail(userEmail)
                .map(Utilisateur::getId)
                .orElse(-1L);
        return stageApi.stages(null).stream()
                .filter(s -> profId.equals(s.encadrantId()))
                .toList();
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(@RequestAttribute("userEmail") String userEmail, Model model) {
        var stages = stagesAffectes(userEmail);
        List<ReunionResponse> reunions = new ArrayList<>();
        List<EtapeResponse> etapes = new ArrayList<>();
        for (StageResponse s : stages) {
            reunions.addAll(suiviApi.reunions(s.id()));
            etapes.addAll(suiviApi.etapes(s.id()));
        }
        long aValider = etapes.stream().filter(e -> !e.validee()).count();
        long validees = etapes.stream().filter(EtapeResponse::validee).count();

        model.addAttribute("stages", stages);
        model.addAttribute("reunions", reunions);
        model.addAttribute("aValider", aValider);
        model.addAttribute("validees", validees);
        return "enseignant/dashboard";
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

    @GetMapping("/etudiants")
    public String etudiants(@RequestAttribute("userEmail") String userEmail,
                            @RequestParam(defaultValue = "0") int page, Model model) {
        var stages = stagesAffectes(userEmail);
        List<EtapeResponse> etapes = new ArrayList<>();
        Map<Long, Integer> progressionParStage = new HashMap<>();
        for (StageResponse s : stages) {
            etapes.addAll(suiviApi.etapes(s.id()));
            var avs = suiviApi.avancements(s.id());
            int pct = avs.isEmpty() ? 0 : avs.get(avs.size() - 1).pourcentage();
            progressionParStage.put(s.id(), pct);
        }
        model.addAttribute("stages", paginer(stages, page, model));
        model.addAttribute("progressionParStage", progressionParStage);
        model.addAttribute("aValider", etapes.stream().filter(e -> !e.validee()).count());
        model.addAttribute("validees", etapes.stream().filter(EtapeResponse::validee).count());
        return "enseignant/etudiants";
    }

    public record ReunionItem(String etudiant, ReunionResponse reunion) { }

    @GetMapping("/reunions")
    public String reunions(@RequestAttribute("userEmail") String userEmail,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        var stages = stagesAffectes(userEmail);
        List<ReunionItem> reunions = new ArrayList<>();
        for (StageResponse s : stages) {
            for (ReunionResponse r : suiviApi.reunions(s.id())) {
                reunions.add(new ReunionItem(s.etudiant(), r));
            }
        }
        model.addAttribute("stages", stages);
        model.addAttribute("reunions", paginer(reunions, page, model));
        return "enseignant/reunions";
    }

    @PostMapping("/reunions")
    public String planifierReunion(@RequestParam Long stageId,
                                   @RequestParam LocalDate date,
                                   @RequestParam LocalTime heure,
                                   @RequestParam String lieu,
                                   RedirectAttributes ra) {
        try {
            suiviApi.ajouterReunion(stageId, new ReunionRequest(LocalDateTime.of(date, heure), lieu, null));
            ra.addFlashAttribute("succes", "Réunion planifiée avec succès !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/reunions";
    }

    @PostMapping("/reunions/{reunionId}/supprimer")
    public String supprimerReunion(@PathVariable Long reunionId, RedirectAttributes ra) {
        try {
            suiviApi.supprimerReunion(reunionId);
            ra.addFlashAttribute("succes", "Réunion annulée !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/reunions";
    }

    public record ObservationItem(String etudiant, ObservationResponse observation) { }

    @GetMapping("/observations")
    public String observations(@RequestAttribute("userEmail") String userEmail,
                               @RequestParam(defaultValue = "0") int page, Model model) {
        var stages = stagesAffectes(userEmail);
        List<ObservationItem> observations = new ArrayList<>();
        for (StageResponse s : stages) {
            for (ObservationResponse obs : suiviApi.observations(s.id())) {
                observations.add(new ObservationItem(s.etudiant(), obs));
            }
        }
        model.addAttribute("stages", stages);
        model.addAttribute("observations", paginer(observations, page, model));
        return "enseignant/observations";
    }

    @PostMapping("/observations")
    public String ajouterObservation(@RequestParam Long stageId,
                                     @RequestParam String texte,
                                     RedirectAttributes ra) {
        try {
            suiviApi.ajouterObservation(stageId, new ObservationRequest(texte, null));
            ra.addFlashAttribute("succes", "Observation publiée !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/observations";
    }

    @PostMapping("/observations/{obsId}/supprimer")
    public String supprimerObservation(@PathVariable Long obsId, RedirectAttributes ra) {
        try {
            suiviApi.supprimerObservation(obsId);
            ra.addFlashAttribute("succes", "Observation supprimée !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/observations";
    }

    public record LivrableItem(String etudiant, LivrableResponse livrable) { }
    public record EtapeItem(String etudiant, EtapeResponse etape) { }

    @GetMapping("/validations")
    public String validations(@RequestAttribute("userEmail") String userEmail,
                              @RequestParam(defaultValue = "0") int page, Model model) {
        var stages = stagesAffectes(userEmail);
        List<EtapeItem> etapes = new ArrayList<>();
        List<LivrableItem> livrables = new ArrayList<>();
        for (StageResponse s : stages) {
            for (EtapeResponse e : suiviApi.etapes(s.id())) {
                etapes.add(new EtapeItem(s.etudiant(), e));
            }
            for (LivrableResponse liv : suiviApi.livrables(s.id())) {
                livrables.add(new LivrableItem(s.etudiant(), liv));
            }
        }
        model.addAttribute("stages", stages);
        model.addAttribute("etapes", paginer(etapes, page, model));
        model.addAttribute("livrables", livrables);
        model.addAttribute("aValider", etapes.stream().filter(i -> !i.etape().validee()).count());
        model.addAttribute("validees", etapes.stream().filter(i -> i.etape().validee()).count());
        return "enseignant/validations";
    }

    @PostMapping("/validations/ajouter")
    public String ajouterEtape(@RequestParam Long stageId,
                               @RequestParam String libelle,
                               RedirectAttributes ra) {
        try {
            suiviApi.ajouterEtape(stageId, new EtapeRequest(libelle));
            ra.addFlashAttribute("succes", "Étape ajoutée !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/validations";
    }

    @PostMapping("/validations/{etapeId}/valider")
    public String validerEtape(@PathVariable Long etapeId, RedirectAttributes ra) {
        try {
            suiviApi.validerEtape(etapeId);
            ra.addFlashAttribute("succes", "Étape validée !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/validations";
    }

    @PostMapping("/validations/{etapeId}/modifier")
    public String modifierEtape(@PathVariable Long etapeId,
                                @RequestParam String libelle,
                                RedirectAttributes ra) {
        try {
            suiviApi.modifierEtape(etapeId, new EtapeRequest(libelle));
            ra.addFlashAttribute("succes", "Étape modifiée !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/validations";
    }

    @PostMapping("/validations/{etapeId}/supprimer")
    public String supprimerEtape(@PathVariable Long etapeId, RedirectAttributes ra) {
        try {
            suiviApi.supprimerEtape(etapeId);
            ra.addFlashAttribute("succes", "Étape supprimée !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/validations";
    }
}
