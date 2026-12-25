package tn.iit.stages.entites;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;

/**
 * Entreprise d'accueil proposant des offres et accueillant des stagiaires.
 */
@Entity
@Table(name = "entreprise")
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 150)
    private String adresse;

    @Column(length = 50)
    private String secteur;

    @Column(length = 100)
    private String contact;

    /** Constructeur sans argument requis par JPA. */
    protected Entreprise() {
    }

    public Entreprise(String nom, String adresse, String secteur, String contact) {
        this.nom = obligatoire(nom, "nom de l'entreprise");
        this.adresse = adresse;
        this.secteur = secteur;
        this.contact = contact;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = obligatoire(nom, "nom de l'entreprise"); }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getSecteur() { return secteur; }
    public void setSecteur(String secteur) { this.secteur = secteur; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
}
