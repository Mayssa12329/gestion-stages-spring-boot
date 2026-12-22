package tn.iit.stages.domain.utilisateur;

import java.util.ArrayList;
import java.util.List;
import tn.iit.stages.domain.candidature.Candidature;
import tn.iit.stages.domain.stage.Stage;

/**
 * Étudiant stagiaire pouvant postuler aux offres et suivre son stage.
 */
public class Etudiant extends Utilisateur {

    private String filiere;
    private String niveau;
    private final List<Stage> stages = new ArrayList<>();
    private final List<Candidature> candidatures = new ArrayList<>();

    public Etudiant(Long id, String nom, String prenom, String email, String motDePasse,
                    String filiere, String niveau) {
        super(id, nom, prenom, email, motDePasse);
        this.filiere = filiere;
        this.niveau = niveau;
    }

    @Override
    public String getRole() {
        return "ETUDIANT";
    }

    public boolean aUnStageNonCloture() {
        return stages.stream().anyMatch(s -> !s.estCloture());
    }

    public void ajouterStage(Stage stage) {
        stages.add(stage);
    }

    public void ajouterCandidature(Candidature candidature) {
        candidatures.add(candidature);
    }

    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }
    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
    public List<Stage> getStages() { return List.copyOf(stages); }
    public List<Candidature> getCandidatures() { return List.copyOf(candidatures); }
}
