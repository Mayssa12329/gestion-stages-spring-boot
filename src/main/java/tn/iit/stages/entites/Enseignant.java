package tn.iit.stages.entites;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;

/**
 * Enseignant encadrant assurant le suivi pédagogique des stages affectés.
 * Entité JPA héritée (stratégie JOINED) de {@link Utilisateur}.
 */
@Entity
@Table(name = "enseignant")
@DiscriminatorValue("ENSEIGNANT")
public class Enseignant extends Utilisateur {

    @Column(nullable = false, length = 50)
    private String specialite;

    /** Stages encadrés par cet enseignant (côté inverse de la relation). */
    @OneToMany(mappedBy = "encadrant")
    private List<Stage> stages = new ArrayList<>();

    /** Constructeur sans argument requis par JPA. */
    protected Enseignant() {
    }

    public Enseignant(String nom, String prenom, String email, String motDePasse, String specialite) {
        super(nom, prenom, email, motDePasse);
        this.specialite = obligatoire(specialite, "spécialité");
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
    public void setSpecialite(String specialite) { this.specialite = obligatoire(specialite, "spécialité"); }
    public List<Stage> getStages() { return List.copyOf(stages); }
}
