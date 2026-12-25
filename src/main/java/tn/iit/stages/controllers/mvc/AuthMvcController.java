package tn.iit.stages.controllers.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.dto.Dtos.EtudiantRequest;
import tn.iit.stages.entites.Utilisateur;
import tn.iit.stages.exceptions.RegleMetierException;
import tn.iit.stages.services.AuthentificationService;
import tn.iit.stages.services.ReferentielApiService;

@Controller
public class AuthMvcController {

    private final AuthentificationService authentificationService;
    private final ReferentielApiService referentielApiService;

    public AuthMvcController(AuthentificationService authentificationService,
                             ReferentielApiService referentielApiService) {
        this.authentificationService = authentificationService;
        this.referentielApiService = referentielApiService;
    }

    @GetMapping({"/", "/login"})
    public String loginPage() {
        return "auth/login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String motDePasse,
                          Model model) {
        try {
            Utilisateur utilisateur = authentificationService.authentifier(email, motDePasse);
            String role = utilisateur.getRole();
            if ("Administrateur".equalsIgnoreCase(role)) {
                return "redirect:/admin/dashboard";
            } else if ("Enseignant".equalsIgnoreCase(role)) {
                return "redirect:/enseignant/dashboard";
            } else {
                return "redirect:/etudiant/dashboard";
            }
        } catch (RegleMetierException e) {
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("email", email);
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String registerPage() {
        return "auth/register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String nomComplet,
                             @RequestParam String matricule,
                             @RequestParam String filiere,
                             @RequestParam String email,
                             @RequestParam String motDePasse,
                             @RequestParam String confirmation,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (!motDePasse.equals(confirmation)) {
            model.addAttribute("erreur", "Les mots de passe ne correspondent pas.");
            return "auth/register";
        }

        // Découper "Nom complet" en prénom + nom
        String[] parts = nomComplet.trim().split("\\s+", 2);
        String prenom = parts[0];
        String nom = parts.length > 1 ? parts[1] : parts[0];

        try {
            referentielApiService.creer(new EtudiantRequest(nom, prenom, email, motDePasse, filiere, matricule));
            redirectAttributes.addFlashAttribute("succes", "Compte créé avec succès ! Connectez-vous maintenant.");
            return "redirect:/login";
        } catch (RegleMetierException e) {
            model.addAttribute("erreur", e.getMessage());
            return "auth/register";
        }
    }
}