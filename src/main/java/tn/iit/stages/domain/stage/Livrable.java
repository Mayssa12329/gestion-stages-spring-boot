package tn.iit.stages.domain.stage;

import java.time.LocalDate;

/**
 * Livrable déposé par l'étudiant (rapport, dépôt Git, présentation, etc.).
 */
public class Livrable {

    private final Stage stage;
    private final String titre;
    private final String lien;
    private final LocalDate dateDepot = LocalDate.now();

    public Livrable(Stage stage, String titre, String lien) {
        this.stage = stage;
        this.titre = titre;
        this.lien = lien;
    }

    public Stage getStage() { return stage; }
    public String getTitre() { return titre; }
    public String getLien() { return lien; }
    public LocalDate getDateDepot() { return dateDepot; }
}
