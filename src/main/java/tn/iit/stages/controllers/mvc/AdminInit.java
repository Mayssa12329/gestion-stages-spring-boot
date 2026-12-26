package tn.iit.stages.controllers.mvc;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import tn.iit.stages.entites.Administrateur;
import tn.iit.stages.repositories.AdministrateurRepository;
import tn.iit.stages.repositories.UtilisateurRepository;

@Configuration
public class AdminInit {

    @Bean
    CommandLineRunner initAdmin(AdministrateurRepository adminRepo,
                                UtilisateurRepository userRepo,
                                PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepo.existsByEmail("admin@iit.tn")) {
                adminRepo.save(new Administrateur(
                        "Admin", "IIT", "admin@iit.tn", passwordEncoder.encode("admin123")));
            }
        };
    }
}
