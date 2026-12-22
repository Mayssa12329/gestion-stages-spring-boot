package tn.iit.stages.domain.utilisateur;

import static tn.iit.stages.domain.RegleMetierException.obligatoire;

/**
 * Classe mère abstraite des utilisateurs de la plateforme.
 */
public abstract class Utilisateur {

    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;

    protected Utilisateur(Long id, String nom, String prenom, String email, String motDePasse) {
        this.id = id;
        this.nom = obligatoire(nom, "nom");
        this.prenom = obligatoire(prenom, "prénom");
        this.email = obligatoire(email, "email").toLowerCase();
        this.motDePasse = obligatoire(motDePasse, "mot de passe");
    }

    public abstract String getRole();

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = obligatoire(nom, "nom"); }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = obligatoire(prenom, "prénom"); }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = obligatoire(email, "email").toLowerCase(); }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = obligatoire(motDePasse, "mot de passe"); }

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
