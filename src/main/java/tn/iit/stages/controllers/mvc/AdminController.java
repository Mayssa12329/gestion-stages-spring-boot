package tn.iit.stages.controllers.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.exceptions.RegleMetierException;
import org.springframework.web.bind.annotation.PathVariable;
import tn.iit.stages.services.OffreApiService;
import tn.iit.stages.services.ReferentielApiService;
import tn.iit.stages.services.StageApiService;
import tn.iit.stages.dto.Dtos.*;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ReferentielApiService referentiel;
    private final StageApiService stageApi;
    private final OffreApiService offreApi;

    public AdminController(ReferentielApiService referentiel, StageApiService stageApi, OffreApiService offreApi) {
        this.referentiel = referentiel;
        this.stageApi = stageApi;
        this.offreApi = offreApi;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("stats", stageApi.statistiques());
        model.addAttribute("stages", stageApi.stages(null));
        return "admin/dashboard";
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
    public String etudiants(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("etudiants", paginer(referentiel.etudiants(), page, model));
        model.addAttribute("stats", stageApi.statistiques());
        return "admin/etudiants";
    }

    @GetMapping("/enseignants")
    public String enseignants(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("enseignants", paginer(referentiel.enseignants(), page, model));
        model.addAttribute("stats", stageApi.statistiques());
        return "admin/enseignants";
    }

    @GetMapping("/entreprises")
    public String entreprises(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("entreprises", paginer(referentiel.entreprises(), page, model));
        model.addAttribute("stats", stageApi.statistiques());
        var stagesParEntreprise = stageApi.stages(null).stream()
                .collect(Collectors.groupingBy(StageResponse::entrepriseId, Collectors.counting()));
        model.addAttribute("stagesParEntreprise", stagesParEntreprise);
        return "admin/entreprises";
    }

    @GetMapping("/stages")
    public String stages(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("stats", stageApi.statistiques());
        model.addAttribute("stages", paginer(stageApi.stages(null), page, model));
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

    // --- Offres et Candidatures ---
    @GetMapping("/offres")
    public String offres(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("offres", paginer(offreApi.offres(), page, model));
        model.addAttribute("candidatures", offreApi.candidatures(null));
        model.addAttribute("entreprises", referentiel.entreprises());
        return "admin/offres";
    }

    @PostMapping("/offres")
    public String creerOffre(@RequestParam String titre,
                             @RequestParam String description,
                             @RequestParam LocalDate dateLimite,
                             @RequestParam Long entrepriseId,
                             RedirectAttributes ra) {
        try {
            offreApi.creer(new OffreRequest(titre, description, dateLimite, entrepriseId));
            ra.addFlashAttribute("succes", "Offre publiée avec succès !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/offres";
    }

    @PostMapping("/candidatures/{id}/valider")
    public String validerCandidature(@PathVariable Long id, RedirectAttributes ra) {
        try {
            offreApi.valider(id);
            ra.addFlashAttribute("succes", "Candidature acceptée et stage créé automatiquement !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/offres";
    }

    @PostMapping("/candidatures/{id}/refuser")
    public String refuserCandidature(@PathVariable Long id, RedirectAttributes ra) {
        try {
            offreApi.refuser(id);
            ra.addFlashAttribute("succes", "Candidature refusée.");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/offres";
    }
}