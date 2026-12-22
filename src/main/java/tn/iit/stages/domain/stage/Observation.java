package tn.iit.stages.domain.stage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import static tn.iit.stages.domain.RegleMetierException.obligatoire;

/**
 * Observation pédagogique formulée par l'encadrant sur un stage.
 */
public class Observation {

    private final Stage stage;
    private final String texte;
    private final Reunion reunion;
    private final LocalDate date = LocalDate.now();
    private final List<Recommandation> recommandations = new ArrayList<>();

    public Observation(Stage stage, String texte, Reunion reunion) {
        this.stage = stage;
        this.texte = texte;
        this.reunion = reunion;
    }

    public Recommandation ajouterRecommandation(String texte) {
        Recommandation recommandation = new Recommandation(obligatoire(texte, "recommandation"), LocalDate.now());
        recommandations.add(recommandation);
        return recommandation;
    }

    public Stage getStage() { return stage; }
    public String getTexte() { return texte; }
    public Reunion getReunion() { return reunion; }
    public LocalDate getDate() { return date; }
    public List<Recommandation> getRecommandations() { return List.copyOf(recommandations); }
}
