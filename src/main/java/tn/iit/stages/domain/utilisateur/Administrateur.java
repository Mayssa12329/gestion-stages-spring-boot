package tn.iit.stages.domain.utilisateur;

/**
 * Administrateur pédagogique gérant les acteurs, entreprises, offres et affectations.
 */
public class Administrateur extends Utilisateur {

    public Administrateur(Long id, String nom, String prenom, String email, String motDePasse) {
        super(id, nom, prenom, email, motDePasse);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
