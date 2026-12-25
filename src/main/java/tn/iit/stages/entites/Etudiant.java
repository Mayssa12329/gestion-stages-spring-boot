package tn.iit.stages.entites;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;

/**
 * Étudiant stagiaire pouvant postuler aux offres et suivre son stage.
 * Entité JPA héritée (stratégie JOINED) de {@link Utilisateur}.
 */
@Entity
@Table(name = "etudiant")
@DiscriminatorValue("ETUDIANT")
public class Etudiant extends Utilisateur {

    @Column(nullable = false, length = 50)
    private String filiere;

    @Column(nullable = false, length = 20)
    private String niveau;

    /** Constructeur sans argument requis par JPA. */
    protected Etudiant() {
    }

    public Etudiant(String nom, String prenom, String email, String motDePasse,
                    String filiere, String niveau) {
        super(nom, prenom, email, motDePasse);
        this.filiere = obligatoire(filiere, "filière");
        this.niveau = obligatoire(niveau, "niveau");
    }

    @Override
    public String getRole() {
        return "ETUDIANT";
    }

    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = obligatoire(filiere, "filière"); }
    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = obligatoire(niveau, "niveau"); }
}
