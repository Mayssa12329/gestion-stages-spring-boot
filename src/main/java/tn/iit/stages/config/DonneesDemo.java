package tn.iit.stages.config;

import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.entites.Administrateur;
import tn.iit.stages.repositories.UtilisateurRepository;
import tn.iit.stages.services.OffreApiService;
import tn.iit.stages.services.ReferentielApiService;

/** Données d'exemple, chargées uniquement avec le profil "demo". */
@Configuration
@Profile("demo")
public class DonneesDemo {
    @Bean
    CommandLineRunner charger(ReferentielApiService referentiel, OffreApiService module,
                              UtilisateurRepository utilisateurs, PasswordEncoder passwordEncoder,
                              JdbcTemplate jdbc) {
        return args -> {
            // Permet de créer un stage avant d'y affecter un étudiant (sur volume DB existant)
            try { jdbc.execute("ALTER TABLE stage ALTER COLUMN etudiant_id DROP NOT NULL"); } catch (Exception ignored) {}
            // Permet aux livrables de type fichier d'avoir un lien externe nul (sur volume DB existant)
            try { jdbc.execute("ALTER TABLE livrable ALTER COLUMN lien DROP NOT NULL"); } catch (Exception ignored) {}
            if (!utilisateurs.existsByEmail("admin@iit.tn")) {
                utilisateurs.save(new Administrateur("Admin", "StagePilot", "admin@iit.tn",
                        passwordEncoder.encode("demo123")));
            }
            // Corrige les anciens mots de passe non hachés éventuels sur un volume existant
            utilisateurs.findAll().forEach(u -> {
                String mdp = u.getMotDePasse();
                if (mdp != null && !mdp.startsWith("$2a$") && !mdp.startsWith("$2b$") && !mdp.startsWith("$2y$")) {
                    u.setMotDePasse(passwordEncoder.encode(mdp));
                    utilisateurs.save(u);
                }
            });
            if (utilisateurs.existsByEmail("sara@iit.tn")) {
                return; // déjà chargées
            }
            referentiel.creer(new EnseignantRequest("Trabelsi", "Sami", "sami@iit.tn", "demo123", "Java"));
            var etudiant = referentiel.creer(new EtudiantRequest(
                    "Ben Ali", "Sara", "sara@iit.tn", "demo123", "GL", "3A"));
            var entreprise = referentiel.creer(new EntrepriseRequest("TechSfax", "Sfax", "IT", "rh@techsfax.tn"));
            var offre = module.creer(new OffreRequest("Application web de suivi", "Stage Spring Boot",
                    LocalDate.now().plusMonths(2), entreprise.id()));
            module.postuler(new CandidatureRequest(etudiant.id(), offre.id(), "https://exemple.tn/cv-sara.pdf"));
        };
    }
}
