package tn.iit.stages.domain.utilisateur;

import java.util.ArrayList;
import java.util.List;
import tn.iit.stages.domain.stage.Stage;

/**
 * Enseignant encadrant assurant le suivi pédagogique des stages affectés.
 */
public class Enseignant extends Utilisateur {

    private String specialite;
    private final List<Stage> stages = new ArrayList<>();

    public Enseignant(Long id, String nom, String prenom, String email, String motDePasse, String specialite) {
        super(id, nom, prenom, email, motDePasse);
        this.specialite = specialite;
    }

    @Override
    public String getRole() {
        return "ENSEIGNANT";
    }

    public void ajouterStage(Stage stage) {
        if (!stages.contains(stage)) {
            stages.add(stage);
        }
    }

    public void retirerStage(Stage stage) {
        stages.remove(stage);
    }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }
    public List<Stage> getStages() { return List.copyOf(stages); }
}
