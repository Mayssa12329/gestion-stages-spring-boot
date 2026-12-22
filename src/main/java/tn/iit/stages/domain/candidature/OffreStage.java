package tn.iit.stages.domain.candidature;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import tn.iit.stages.domain.entreprise.Entreprise;
import static tn.iit.stages.domain.RegleMetierException.obligatoire;

/**
 * Offre de stage publiée pour une entreprise d'accueil.
 */
public class OffreStage {

    private final Long id;
    private String titre;
    private String description;
    private LocalDate dateLimite;
    private final Entreprise entreprise;
    private StatutOffre statut = StatutOffre.OUVERTE;
    private final List<Candidature> candidatures = new ArrayList<>();

    public OffreStage(Long id, String titre, String description, LocalDate dateLimite, Entreprise entreprise) {
        this.id = id;
        this.titre = obligatoire(titre, "titre");
        this.description = description;
        this.dateLimite = Objects.requireNonNull(dateLimite, "La date limite est obligatoire");
        this.entreprise = Objects.requireNonNull(entreprise, "L'entreprise est obligatoire");
    }

    public boolean estOuverte() {
        return statut == StatutOffre.OUVERTE && !LocalDate.now().isAfter(dateLimite);
    }

    public void fermer() {
        this.statut = StatutOffre.FERMEE;
    }

    public void ajouterCandidature(Candidature candidature) {
        candidatures.add(candidature);
    }

    public Long getId() { return id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = obligatoire(titre, "titre"); }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDateLimite() { return dateLimite; }
    public void setDateLimite(LocalDate dateLimite) { this.dateLimite = dateLimite; }
    public Entreprise getEntreprise() { return entreprise; }
    public StatutOffre getStatut() { return statut; }
    public List<Candidature> getCandidatures() { return List.copyOf(candidatures); }
}
