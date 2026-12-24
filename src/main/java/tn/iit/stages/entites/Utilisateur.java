package tn.iit.stages.entites;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;

/**
 * Classe mère des utilisateurs de la plateforme.
 *
 * <p>Entité JPA abstraite : la hiérarchie (Etudiant, Enseignant, Administrateur)
 * est persistée avec la stratégie d'héritage {@link InheritanceType#JOINED}
 * (une table par classe concrète, reliées par leur clé primaire).</p>
 */
@Entity
@Table(name = "utilisateur")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "type_utilisateur", discriminatorType = DiscriminatorType.STRING)
public abstract class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String nom;

    @Column(nullable = false, length = 50)
    private String prenom;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "mot_de_passe", nullable = false, length = 100)
    private String motDePasse;

    /** Constructeur sans argument requis par JPA. */
    protected Utilisateur() {
    }

    protected Utilisateur(String nom, String prenom, String email, String motDePasse) {
        this.nom = obligatoire(nom, "nom");
        this.prenom = obligatoire(prenom, "prénom");
        this.email = obligatoire(email, "email").toLowerCase();
        this.motDePasse = obligatoire(motDePasse, "mot de passe");
    }

    /** Rôle métier de l'utilisateur (non persistant). */
    public abstract String getRole();

    /**
     * Vérifie que les identifiants fournis correspondent à cet utilisateur.
     *
     * <p>Point d'entrée commun à tous les acteurs (Administrateur, Enseignant,
     * Étudiant) : l'authentification se fait par email + mot de passe.</p>
     *
     * @return {@code true} si l'email et le mot de passe correspondent, sinon {@code false}.
     */
    public boolean sAuthentifier(String email, String motDePasse) {
        if (email == null || motDePasse == null) {
            return false;
        }
        return this.email.equalsIgnoreCase(email.trim()) && this.motDePasse.equals(motDePasse);
    }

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
