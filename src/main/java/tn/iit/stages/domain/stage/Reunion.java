package tn.iit.stages.domain.stage;

import java.time.LocalDateTime;
import static tn.iit.stages.domain.RegleMetierException.obligatoire;
import static tn.iit.stages.domain.RegleMetierException.verifier;

/**
 * Réunion de suivi planifiée entre l'enseignant encadrant et l'étudiant.
 */
public class Reunion {

    private final Stage stage;
    private LocalDateTime date;
    private String lieu;
    private String compteRendu;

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

    public Stage getStage() { return stage; }
    public LocalDateTime getDate() { return date; }
    public String getLieu() { return lieu; }
    public String getCompteRendu() { return compteRendu; }
    public void setCompteRendu(String compteRendu) { this.compteRendu = compteRendu; }
}
