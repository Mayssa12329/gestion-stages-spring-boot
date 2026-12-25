package tn.iit.stages.entites;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Administrateur pédagogique gérant les acteurs, entreprises, offres et affectations.
 * Entité JPA héritée (stratégie JOINED) de {@link Utilisateur}.
 */
@Entity
@Table(name = "administrateur")
@DiscriminatorValue("ADMIN")
public class Administrateur extends Utilisateur {

    /** Constructeur sans argument requis par JPA. */
    protected Administrateur() {
    }

    public Administrateur(String nom, String prenom, String email, String motDePasse) {
        super(nom, prenom, email, motDePasse);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
