package tn.iit.stages.domain.stage;

import java.time.LocalDate;

/**
 * Déclaration d'avancement périodique effectuée par l'étudiant.
 */
public class Avancement {

    private final Stage stage;
    private final String description;
    private final int pourcentage;
    private final LocalDate date = LocalDate.now();

    public Avancement(Stage stage, String description, int pourcentage) {
        this.stage = stage;
        this.description = description;
        this.pourcentage = pourcentage;
    }

    public boolean estValide() {
        return pourcentage >= 0 && pourcentage <= 100;
    }

    public Stage getStage() { return stage; }
    public String getDescription() { return description; }
    public int getPourcentage() { return pourcentage; }
    public LocalDate getDate() { return date; }
}
