package tn.iit.stages.entites;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;

/**
 * Observation pédagogique formulée par l'encadrant sur un stage.
 * Relation N-1 vers {@link Stage} et 1-N vers {@link Recommandation}.
 */
@Entity
@Table(name = "observation")
public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @Column(nullable = false, length = 500)
    private String texte;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "reunion_id")
    private Reunion reunion;

    @Column(nullable = false)
    private LocalDate date;

    @OneToMany(mappedBy = "observation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Recommandation> recommandations = new ArrayList<>();

    /** Constructeur sans argument requis par JPA. */
    protected Observation() {
    }

    public Observation(Stage stage, String texte, Reunion reunion) {
        this.stage = stage;
        this.texte = texte;
        this.reunion = reunion;
        this.date = LocalDate.now();
    }

    public Recommandation ajouterRecommandation(String texte) {
        Recommandation recommandation =
                new Recommandation(this, obligatoire(texte, "recommandation"), LocalDate.now());
        recommandations.add(recommandation);
        return recommandation;
    }

    public void modifier(String texte) {
        this.texte = obligatoire(texte, "observation");
    }

    public boolean retirerRecommandation(Long recommandationId) {
        return recommandations.removeIf(r -> recommandationId.equals(r.getId()));
    }

    public Long getId() { return id; }
    public Stage getStage() { return stage; }
    public String getTexte() { return texte; }
    public Reunion getReunion() { return reunion; }
    public LocalDate getDate() { return date; }
    public List<Recommandation> getRecommandations() { return List.copyOf(recommandations); }
}
