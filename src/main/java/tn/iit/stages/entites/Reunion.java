package tn.iit.stages.entites;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;
import static tn.iit.stages.exceptions.RegleMetierException.verifier;

/**
 * Réunion de suivi planifiée entre l'enseignant encadrant et l'étudiant.
 * Côté maître de la relation N-1 vers {@link Stage}.
 */
@Entity
@Table(name = "reunion")
public class Reunion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @Column(name = "date_reunion", nullable = false)
    private LocalDateTime date;

    @Column(nullable = false, length = 100)
    private String lieu;

    @Column(name = "compte_rendu", length = 500)
    private String compteRendu;

    /** Constructeur sans argument requis par JPA. */
    protected Reunion() {
    }

    public Reunion(Stage stage, LocalDateTime date, String lieu) {
        this.stage = stage;
        fixer(date, lieu);
    }

    public boolean estPassee() {
        return date.isBefore(LocalDateTime.now());
    }

    public void reprogrammer(LocalDateTime nouvelleDate, String nouveauLieu) {
        verifier(!estPassee(), "Impossible de modifier une réunion passée");
        fixer(nouvelleDate, nouveauLieu);
    }

    private void fixer(LocalDateTime date, String lieu) {
        verifier(date != null && date.isAfter(LocalDateTime.now()), "La date doit être future");
        this.lieu = obligatoire(lieu, "lieu");
        this.date = date;
    }

    public Long getId() { return id; }
    public Stage getStage() { return stage; }
    public LocalDateTime getDate() { return date; }
    public String getLieu() { return lieu; }
    public String getCompteRendu() { return compteRendu; }
    public void setCompteRendu(String compteRendu) { this.compteRendu = compteRendu; }
}
