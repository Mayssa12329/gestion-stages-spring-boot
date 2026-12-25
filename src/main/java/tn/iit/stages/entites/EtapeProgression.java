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
import static tn.iit.stages.exceptions.RegleMetierException.verifier;

/**
 * Étape de progression d'un stage pouvant être validée par l'encadrant.
 * Côté maître de la relation N-1 vers {@link Stage}.
 */
@Entity
@Table(name = "etape_progression")
public class EtapeProgression {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @Column(nullable = false, length = 150)
    private String libelle;

    @Column(nullable = false)
    private boolean validee;

    @Column(name = "date_validation")
    private LocalDate dateValidation;

    /** Constructeur sans argument requis par JPA. */
    protected EtapeProgression() {
    }

    public EtapeProgression(Stage stage, String libelle) {
        this.stage = stage;
        this.libelle = libelle;
    }

    public void valider() {
        verifier(!validee, "Étape déjà validée");
        this.validee = true;
        this.dateValidation = LocalDate.now();
    }

    public void renommer(String libelle) {
        this.libelle = obligatoire(libelle, "libellé");
    }

    public Long getId() { return id; }
    public Stage getStage() { return stage; }
    public String getLibelle() { return libelle; }
    public boolean isValidee() { return validee; }
    public LocalDate getDateValidation() { return dateValidation; }
}
