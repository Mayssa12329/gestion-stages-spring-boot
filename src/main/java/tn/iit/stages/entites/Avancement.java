package tn.iit.stages.entites;

import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;
import static tn.iit.stages.exceptions.RegleMetierException.verifier;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/**
 * Déclaration d'avancement périodique effectuée par l'étudiant.
 * Côté maître de la relation N-1 vers {@link Stage}.
 */
@Entity
@Table(name = "avancement")
public class Avancement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @Column(nullable = false, length = 300)
    private String description;

    @Column(nullable = false)
    private int pourcentage;

    @Column(nullable = false)
    private LocalDate date;

    /** Constructeur sans argument requis par JPA. */
    protected Avancement() {
    }

    public Avancement(Stage stage, String description, int pourcentage) {
        this.stage = stage;
        this.description = description;
        this.pourcentage = pourcentage;
        this.date = LocalDate.now();
    }

    public boolean estValide() {
        return pourcentage >= 0 && pourcentage <= 100;
    }

    public void modifier(String description, int pourcentage) {
        verifier(pourcentage >= 0 && pourcentage <= 100, "Le pourcentage doit être entre 0 et 100");
        this.description = obligatoire(description, "description");
        this.pourcentage = pourcentage;
    }

    public Long getId() { return id; }
    public Stage getStage() { return stage; }
    public String getDescription() { return description; }
    public int getPourcentage() { return pourcentage; }
    public LocalDate getDate() { return date; }
}
