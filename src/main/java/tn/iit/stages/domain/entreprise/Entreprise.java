package tn.iit.stages.domain.entreprise;

import java.util.ArrayList;
import java.util.List;
import tn.iit.stages.domain.candidature.OffreStage;
import tn.iit.stages.domain.stage.Stage;
import static tn.iit.stages.domain.RegleMetierException.obligatoire;

/**
 * Entreprise d'accueil proposant des offres et accueillant des stagiaires.
 */
public class Entreprise {

    private final Long id;
    private String nom;
    private String adresse;
    private String secteur;
    private String contact;
    private final List<OffreStage> offres = new ArrayList<>();
    private final List<Stage> stages = new ArrayList<>();

    public Entreprise(Long id, String nom, String adresse, String secteur, String contact) {
        this.id = id;
        this.nom = obligatoire(nom, "nom de l'entreprise");
        this.adresse = adresse;
        this.secteur = secteur;
        this.contact = contact;
    }

    public void ajouterOffre(OffreStage offre) { offres.add(offre); }
    public void ajouterStage(Stage stage) { stages.add(stage); }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = obligatoire(nom, "nom de l'entreprise"); }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getSecteur() { return secteur; }
    public void setSecteur(String secteur) { this.secteur = secteur; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public List<OffreStage> getOffres() { return List.copyOf(offres); }
    public List<Stage> getStages() { return List.copyOf(stages); }
}
