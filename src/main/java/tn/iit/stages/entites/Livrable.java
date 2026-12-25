package tn.iit.stages.entites;

import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;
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
 * Livrable déposé par l'étudiant (rapport, dépôt Git, présentation, etc.).
 * Côté maître de la relation N-1 vers {@link Stage}.
 */
@Entity
@Table(name = "livrable")
public class Livrable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(nullable = false, length = 300)
    private String lien;

    @Column(name = "date_depot", nullable = false)
    private LocalDate dateDepot;

    /** Constructeur sans argument requis par JPA. */
    protected Livrable() {
    }

    public Livrable(Stage stage, String titre, String lien) {
        this.stage = stage;
        this.titre = titre;
        this.lien = lien;
        this.dateDepot = LocalDate.now();
    }

    public void modifier(String titre, String lien) {
        this.titre = obligatoire(titre, "titre");
        this.lien = obligatoire(lien, "lien");
    }

    public Long getId() { return id; }
    public Stage getStage() { return stage; }
    public String getTitre() { return titre; }
    public String getLien() { return lien; }
    public LocalDate getDateDepot() { return dateDepot; }
}
