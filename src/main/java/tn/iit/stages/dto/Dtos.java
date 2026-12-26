package tn.iit.stages.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import tn.iit.stages.entites.*;

/** Objets échangés avec le client. "...Request" = entrée, "...Response" = sortie. */
public final class Dtos {
    private Dtos() {
    }

    // ----- Utilisateurs (le mot de passe n'est jamais renvoyé) -----
    public record LoginRequest(@NotBlank String email, @NotBlank String motDePasse) {
    }

    public record LoginResponse(Long id, String nomComplet, String email, String role) {
        public static LoginResponse of(Utilisateur u) {
            return new LoginResponse(u.getId(), u.getNomComplet(), u.getEmail(), u.getRole());
        }
    }

    /** motDePasse : obligatoire à la création, facultatif à la modification. */
    public record EtudiantRequest(@NotBlank @Size(max = 50) String nom, @NotBlank @Size(max = 50) String prenom,
                                  @NotBlank @Email @Size(max = 100) String email,
                                  @Size(max = 100) String motDePasse,
                                  @NotBlank @Size(max = 50) String filiere,
                                  @NotBlank @Size(max = 20) String niveau) {
    }

    public record EtudiantResponse(Long id, String nom, String prenom, String email, String filiere, String niveau) {
        public static EtudiantResponse of(Etudiant e) {
            return new EtudiantResponse(e.getId(), e.getNom(), e.getPrenom(), e.getEmail(),
                    e.getFiliere(), e.getNiveau());
        }
    }

    public record EnseignantRequest(@NotBlank @Size(max = 50) String nom, @NotBlank @Size(max = 50) String prenom,
                                    @NotBlank @Email @Size(max = 100) String email,
                                    @Size(max = 100) String motDePasse,
                                    @NotBlank @Size(max = 50) String specialite) {
    }

    public record EnseignantResponse(Long id, String nom, String prenom, String email, String specialite) {
        public static EnseignantResponse of(Enseignant e) {
            return new EnseignantResponse(e.getId(), e.getNom(), e.getPrenom(), e.getEmail(), e.getSpecialite());
        }
    }

    public record EntrepriseRequest(@NotBlank @Size(max = 100) String nom, @Size(max = 150) String adresse,
                                    @Size(max = 50) String secteur, @Size(max = 100) String contact) {
    }

    public record EntrepriseResponse(Long id, String nom, String adresse, String secteur, String contact) {
        public static EntrepriseResponse of(Entreprise e) {
            return new EntrepriseResponse(e.getId(), e.getNom(), e.getAdresse(), e.getSecteur(), e.getContact());
        }
    }

    // ----- Stages -----
    public record StageRequest(@NotBlank @Size(max = 150) String sujet, Long etudiantId,
                               @NotNull Long entrepriseId, LocalDate dateDebut, LocalDate dateFin) {
    }

    public record EncadrantRequest(@NotNull Long enseignantId) {
    }

    public record StatutStageRequest(@NotNull StatutStage statut) {
    }

    public record StageResponse(Long id, String sujet, LocalDate dateDebut, LocalDate dateFin, StatutStage statut,
                                Long etudiantId, String etudiant, Long entrepriseId, String entreprise,
                                Long encadrantId, String encadrant,
                                Long candidatureId, Long offreId, String offreTitre) {
        public static StageResponse of(Stage s) {
            Etudiant etu = s.getEtudiant();
            Enseignant prof = s.getEncadrant();
            Candidature cand = s.getCandidature();
            OffreStage offre = s.getOffre();
            return new StageResponse(s.getId(), s.getSujet(), s.getDateDebut(), s.getDateFin(), s.getStatut(),
                    etu == null ? null : etu.getId(), etu == null ? null : etu.getNomComplet(),
                    s.getEntreprise().getId(), s.getEntreprise().getNom(),
                    prof == null ? null : prof.getId(), prof == null ? null : prof.getNomComplet(),
                    cand == null ? null : cand.getId(),
                    offre == null ? null : offre.getId(),
                    offre == null ? null : offre.getTitre());
        }
    }

    // ----- Suivi -----
    /** date doit être future ; compteRendu sert à la modification. */
    public record ReunionRequest(@NotNull LocalDateTime date, @NotBlank @Size(max = 100) String lieu,
                                 @Size(max = 500) String compteRendu) {
    }

    public record ReunionResponse(Long id, LocalDateTime date, String lieu, String compteRendu) {
        public static ReunionResponse of(Reunion r) {
            return new ReunionResponse(r.getId(), r.getDate(), r.getLieu(), r.getCompteRendu());
        }
    }

    public record ObservationRequest(@NotBlank @Size(max = 500) String texte, Long reunionId) {
    }

    public record RecommandationRequest(@NotBlank @Size(max = 300) String texte) {
    }

    public record RecommandationResponse(Long id, String texte, LocalDate date) {
        public static RecommandationResponse of(Recommandation r) {
            return new RecommandationResponse(r.getId(), r.getTexte(), r.getDate());
        }
    }

    public record ObservationResponse(Long id, String texte, LocalDate date, Long reunionId,
                                      List<RecommandationResponse> recommandations) {
        public static ObservationResponse of(Observation o) {
            return new ObservationResponse(o.getId(), o.getTexte(), o.getDate(),
                    o.getReunion() == null ? null : o.getReunion().getId(),
                    o.getRecommandations().stream().map(RecommandationResponse::of).toList());
        }
    }

    public record AvancementRequest(@NotBlank @Size(max = 300) String description,
                                    @NotNull @Min(0) @Max(100) Integer pourcentage) {
    }

    public record AvancementResponse(Long id, String description, int pourcentage, LocalDate date) {
        public static AvancementResponse of(Avancement a) {
            return new AvancementResponse(a.getId(), a.getDescription(), a.getPourcentage(), a.getDate());
        }
    }

    public record LivrableRequest(@NotBlank @Size(max = 150) String titre, @NotBlank @Size(max = 300) String lien,
                                  Long avancementId) {
        public LivrableRequest(String titre, String lien) {
            this(titre, lien, null);
        }
    }

    public record LivrableResponse(Long id, String titre, String lien, LocalDate dateDepot,
                                   Long avancementId, String avancementDescription,
                                   String nomFichier, String typeContenu) {
        public static LivrableResponse of(Livrable l) {
            Avancement av = l.getAvancement();
            return new LivrableResponse(
                    l.getId(), l.getTitre(), l.getLien(), l.getDateDepot(),
                    av == null ? null : av.getId(),
                    av == null ? null : av.getDescription(),
                    l.getNomFichier(), l.getTypeContenu());
        }
    }

    public record EtapeRequest(@NotBlank @Size(max = 150) String libelle) {
    }

    public record EtapeResponse(Long id, String libelle, boolean validee, LocalDate dateValidation) {
        public static EtapeResponse of(EtapeProgression e) {
            return new EtapeResponse(e.getId(), e.getLibelle(), e.isValidee(), e.getDateValidation());
        }
    }

    // ----- Offres et candidatures -----
    public record OffreRequest(@NotBlank @Size(max = 150) String titre, @Size(max = 2000) String description,
                               @NotNull LocalDate dateLimite, @NotNull Long entrepriseId) {
    }

    public record OffreResponse(Long id, String titre, String description, LocalDate dateLimite,
                                StatutOffre statut, Long entrepriseId, String entreprise) {
        public static OffreResponse of(OffreStage o) {
            return new OffreResponse(o.getId(), o.getTitre(), o.getDescription(), o.getDateLimite(),
                    o.getStatut(), o.getEntreprise().getId(), o.getEntreprise().getNom());
        }
    }

    public record CandidatureRequest(@NotNull Long etudiantId, @NotNull Long offreId,
                                     @NotBlank @Size(max = 255) String lienCV) {
    }

    public record CandidatureResponse(Long id, LocalDate dateCandidature, StatutCandidature statut, String lienCV,
                                      Long etudiantId, String etudiant, Long offreId, String offre) {
        public static CandidatureResponse of(Candidature c) {
            return new CandidatureResponse(c.getId(), c.getDateCandidature(), c.getStatut(), c.getLienCV(),
                    c.getEtudiant().getId(), c.getEtudiant().getNomComplet(),
                    c.getOffre().getId(), c.getOffre().getTitre());
        }
    }
}
