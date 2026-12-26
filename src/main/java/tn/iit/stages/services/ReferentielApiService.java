package tn.iit.stages.services;

import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;
import static tn.iit.stages.exceptions.RegleMetierException.verifier;

import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.entites.*;
import tn.iit.stages.exceptions.IntrouvableException;
import tn.iit.stages.repositories.*;

/** Étudiants, enseignants et entreprises. */
@Service
@Transactional
public class ReferentielApiService {
    private final EtudiantRepository etudiants;
    private final EnseignantRepository enseignants;
    private final EntrepriseRepository entreprises;
    private final UtilisateurRepository utilisateurs;
    private final EnseignantService enseignantService;
    private final PasswordEncoder passwordEncoder;

    public ReferentielApiService(EtudiantRepository etudiants, EnseignantRepository enseignants,
                                 EntrepriseRepository entreprises, UtilisateurRepository utilisateurs,
                                 EnseignantService enseignantService, PasswordEncoder passwordEncoder) {
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
        this.utilisateurs = utilisateurs;
        this.enseignantService = enseignantService;
        this.passwordEncoder = passwordEncoder;
    }

    // Étudiants
    public List<EtudiantResponse> etudiants() {
        return etudiants.findAll().stream().map(EtudiantResponse::of).toList();
    }

    public EtudiantResponse etudiant(Long id) {
        return EtudiantResponse.of(chercherEtudiant(id));
    }

    public EtudiantResponse creer(EtudiantRequest r) {
        verifierEmailLibre(r.email());
        Etudiant e = new Etudiant(r.nom(), r.prenom(), r.email(),
                passwordEncoder.encode(obligatoire(r.motDePasse(), "mot de passe")), r.filiere(), r.niveau());
        return EtudiantResponse.of(etudiants.save(e));
    }

    public EtudiantResponse modifier(Long id, EtudiantRequest r) {
        Etudiant e = chercherEtudiant(id);
        modifierCompte(e, r.nom(), r.prenom(), r.email(), r.motDePasse());
        e.setFiliere(r.filiere());
        e.setNiveau(r.niveau());
        return EtudiantResponse.of(e);
    }

    public void supprimerEtudiant(Long id) {
        etudiants.delete(chercherEtudiant(id));
    }

    // Enseignants
    public List<EnseignantResponse> enseignants() {
        return enseignants.findAll().stream().map(EnseignantResponse::of).toList();
    }

    public EnseignantResponse enseignant(Long id) {
        return EnseignantResponse.of(chercherEnseignant(id));
    }

    public List<EtudiantResponse> etudiantsDe(Long enseignantId) {
        return enseignantService.consulterEtudiantsAffectes(chercherEnseignant(enseignantId)).stream()
                .map(e -> etudiant(e.getId()))
                .toList();
    }

    public EnseignantResponse creer(EnseignantRequest r) {
        verifierEmailLibre(r.email());
        Enseignant e = new Enseignant(r.nom(), r.prenom(), r.email(),
                passwordEncoder.encode(obligatoire(r.motDePasse(), "mot de passe")), r.specialite());
        return EnseignantResponse.of(enseignants.save(e));
    }

    public EnseignantResponse modifier(Long id, EnseignantRequest r) {
        Enseignant e = chercherEnseignant(id);
        modifierCompte(e, r.nom(), r.prenom(), r.email(), r.motDePasse());
        e.setSpecialite(r.specialite());
        return EnseignantResponse.of(e);
    }

    public void supprimerEnseignant(Long id) {
        enseignants.delete(chercherEnseignant(id));
    }

    // Entreprises
    public List<EntrepriseResponse> entreprises() {
        return entreprises.findAll().stream().map(EntrepriseResponse::of).toList();
    }

    public EntrepriseResponse entreprise(Long id) {
        return EntrepriseResponse.of(chercherEntreprise(id));
    }

    public EntrepriseResponse creer(EntrepriseRequest r) {
        Entreprise e = new Entreprise(r.nom(), r.adresse(), r.secteur(), r.contact());
        return EntrepriseResponse.of(entreprises.save(e));
    }

    public EntrepriseResponse modifier(Long id, EntrepriseRequest r) {
        Entreprise e = chercherEntreprise(id);
        e.setNom(r.nom());
        e.setAdresse(r.adresse());
        e.setSecteur(r.secteur());
        e.setContact(r.contact());
        return EntrepriseResponse.of(e);
    }

    public void supprimerEntreprise(Long id) {
        entreprises.delete(chercherEntreprise(id));
    }

    // Recherches partagées avec les autres services API
    Etudiant chercherEtudiant(Long id) {
        return etudiants.findById(id).orElseThrow(() -> new IntrouvableException("Étudiant", id));
    }

    Enseignant chercherEnseignant(Long id) {
        return enseignants.findById(id).orElseThrow(() -> new IntrouvableException("Enseignant", id));
    }

    Entreprise chercherEntreprise(Long id) {
        return entreprises.findById(id).orElseThrow(() -> new IntrouvableException("Entreprise", id));
    }

    private void verifierEmailLibre(String email) {
        verifier(!utilisateurs.existsByEmail(email.trim().toLowerCase()), "Cet email est déjà utilisé");
    }

    private void modifierCompte(Utilisateur u, String nom, String prenom, String email, String motDePasse) {
        if (!u.getEmail().equalsIgnoreCase(email.trim())) {
            verifierEmailLibre(email);
        }
        u.setNom(nom);
        u.setPrenom(prenom);
        u.setEmail(email);
        if (motDePasse != null && !motDePasse.isBlank()) {
            u.setMotDePasse(passwordEncoder.encode(motDePasse));
        }
    }
}
