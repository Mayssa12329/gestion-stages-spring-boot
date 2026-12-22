package tn.iit.stages.domain.stage;

import java.time.LocalDate;
import static tn.iit.stages.domain.RegleMetierException.verifier;

/**
 * Étape de progression d'un stage pouvant être validée par l'encadrant.
 */
public class EtapeProgression {

    private final Stage stage;
    private final String libelle;
    private boolean validee;
    private LocalDate dateValidation;

    public EtapeProgression(Stage stage, String libelle) {
        this.stage = stage;
        this.libelle = libelle;
    }

    public void valider() {
        verifier(!validee, "Étape déjà validée");
        this.validee = true;
        this.dateValidation = LocalDate.now();
    }

    public Stage getStage() { return stage; }
    public String getLibelle() { return libelle; }
    public boolean isValidee() { return validee; }
    public LocalDate getDateValidation() { return dateValidation; }
}
