package tn.iit.stages.config;

import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.repositories.UtilisateurRepository;
import tn.iit.stages.services.OffreApiService;
import tn.iit.stages.services.ReferentielApiService;

/** Données d'exemple, chargées uniquement avec le profil "demo". */
@Configuration
@Profile("demo")
public class DonneesDemo {
    @Bean
    CommandLineRunner charger(ReferentielApiService referentiel, OffreApiService module,
                              UtilisateurRepository utilisateurs) {
        return args -> {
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
