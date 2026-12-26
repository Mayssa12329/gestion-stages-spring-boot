package tn.iit.stages.entites;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import tn.iit.stages.entites.Entreprise;
import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;

/**
 * Offre de stage publiée pour une entreprise d'accueil.
 *
 * <p>Relation N-1 unidirectionnelle vers {@link Entreprise} (côté maître) et
 * relation 1-N inverse vers {@link Candidature}.</p>
 */
@Entity
@Table(name = "offre_stage")
public class OffreStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "date_limite", nullable = false)
    private LocalDate dateLimite;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutOffre statut = StatutOffre.OUVERTE;

    @OneToMany(mappedBy = "offre", cascade = CascadeType.ALL)
    private List<Candidature> candidatures = new ArrayList<>();

    /** Constructeur sans argument requis par JPA. */
    protected OffreStage() {
    }

    public OffreStage(String titre, String description, LocalDate dateLimite, Entreprise entreprise) {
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

    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = Objects.requireNonNull(entreprise, "L'entreprise est obligatoire");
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
