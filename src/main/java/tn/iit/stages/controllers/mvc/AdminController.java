package tn.iit.stages.controllers.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.exceptions.RegleMetierException;
import tn.iit.stages.services.ReferentielApiService;
import tn.iit.stages.services.StageApiService;
import tn.iit.stages.dto.Dtos.*;
import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ReferentielApiService referentiel;
    private final StageApiService stageApi;

    public AdminController(ReferentielApiService referentiel, StageApiService stageApi) {
        this.referentiel = referentiel;
        this.stageApi = stageApi;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("stats", stageApi.statistiques());
        model.addAttribute("stages", stageApi.stages(null));
        return "admin/dashboard";
    }

    @GetMapping("/etudiants")
    public String etudiants(Model model) {
        model.addAttribute("etudiants", referentiel.etudiants());
        model.addAttribute("stats", stageApi.statistiques());
        return "admin/etudiants";
    }

    @GetMapping("/enseignants")
    public String enseignants(Model model) {
        model.addAttribute("enseignants", referentiel.enseignants());
        model.addAttribute("stats", stageApi.statistiques());
        return "admin/enseignants";
    }

    @GetMapping("/entreprises")
    public String entreprises(Model model) {
        model.addAttribute("entreprises", referentiel.entreprises());
        model.addAttribute("stats", stageApi.statistiques());
        var stagesParEntreprise = stageApi.stages(null).stream()
                .collect(Collectors.groupingBy(StageResponse::entrepriseId, Collectors.counting()));
        model.addAttribute("stagesParEntreprise", stagesParEntreprise);
        return "admin/entreprises";
    }

    @GetMapping("/stages")
    public String stages(Model model) {
        model.addAttribute("stats", stageApi.statistiques());
        model.addAttribute("stages", stageApi.stages(null));
        return "admin/stages";
    }

    @GetMapping("/statistiques")
    public String statistiques(Model model) {
        model.addAttribute("stats", stageApi.statistiques());
        return "admin/statistiques";
    }

    @GetMapping("/affectations/nouvelle")
    public String nouvelleAffectation(Model model) {
        model.addAttribute("stages", stageApi.stages(null));
        model.addAttribute("enseignants", referentiel.enseignants());
        return "admin/affectation-form";
    }

    @PostMapping("/affectations/nouvelle")
    public String confirmerAffectation(@RequestParam Long stageId,
                                       @RequestParam Long enseignantId,
                                       RedirectAttributes redirectAttributes) {
        try {
            stageApi.affecter(stageId, enseignantId);
            redirectAttributes.addFlashAttribute("succes", "Enseignant affecté avec succès !");
            return "redirect:/admin/stages";
        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/admin/affectations/nouvelle";
        }
    }
        // --- Ajouter une entreprise ---
    @GetMapping("/entreprises/nouvelle")
    public String nouvelleEntrepriseForm() {
        return "admin/entreprise-form";
    }

    @PostMapping("/entreprises/nouvelle")
    public String creerEntreprise(@RequestParam String nom,
                                  @RequestParam String adresse,
                                  @RequestParam String secteur,
                                  @RequestParam String contact,
                                  RedirectAttributes ra) {
        try {
            referentiel.creer(new EntrepriseRequest(nom, adresse, secteur, contact));
            ra.addFlashAttribute("succes", "Entreprise ajoutée avec succès !");
            return "redirect:/admin/entreprises";
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/admin/entreprises/nouvelle";
        }
    }

    // --- Ajouter un enseignant ---
    @GetMapping("/enseignants/nouveau")
    public String nouvelEnseignantForm() {
        return "admin/enseignant-form";
    }

    @PostMapping("/enseignants/nouveau")
    public String creerEnseignant(@RequestParam String nom,
                                  @RequestParam String prenom,
                                  @RequestParam String email,
                                  @RequestParam String motDePasse,
                                  @RequestParam String specialite,
                                  RedirectAttributes ra) {
        try {
            referentiel.creer(new EnseignantRequest(nom, prenom, email, motDePasse, specialite));
            ra.addFlashAttribute("succes", "Enseignant ajouté avec succès !");
            return "redirect:/admin/enseignants";
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/admin/enseignants/nouveau";
        }
    }

    // --- Ajouter un étudiant ---
    @GetMapping("/etudiants/nouveau")
    public String nouvelEtudiantForm() {
        return "admin/etudiant-form";
    }

    @PostMapping("/etudiants/nouveau")
    public String creerEtudiant(@RequestParam String nom,
                                @RequestParam String prenom,
                                @RequestParam String email,
                                @RequestParam String motDePasse,
                                @RequestParam String filiere,
                                @RequestParam String niveau,
                                RedirectAttributes ra) {
        try {
            referentiel.creer(new EtudiantRequest(nom, prenom, email, motDePasse, filiere, niveau));
            ra.addFlashAttribute("succes", "Étudiant ajouté avec succès !");
            return "redirect:/admin/etudiants";
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/admin/etudiants/nouveau";
        }
    }
        // --- Créer un stage ---
    @GetMapping("/stages/nouveau")
    public String nouveauStageForm(Model model) {
        model.addAttribute("etudiants", referentiel.etudiants());
        model.addAttribute("entreprises", referentiel.entreprises());
        return "admin/stage-form";
    }

    @PostMapping("/stages/nouveau")
    public String creerStage(@RequestParam String sujet,
                             @RequestParam Long etudiantId,
                             @RequestParam Long entrepriseId,
                             @RequestParam(required = false) LocalDate dateDebut,
                             @RequestParam(required = false) LocalDate dateFin,
                             RedirectAttributes ra) {
        try {
            stageApi.creer(new StageRequest(sujet, etudiantId, entrepriseId, dateDebut, dateFin));
            ra.addFlashAttribute("succes", "Stage créé avec succès !");
            return "redirect:/admin/stages";
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/admin/stages/nouveau";
        }
    }
}