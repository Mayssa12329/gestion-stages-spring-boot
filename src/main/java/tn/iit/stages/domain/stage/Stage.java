package tn.iit.stages.domain.stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import tn.iit.stages.domain.entreprise.Entreprise;
import tn.iit.stages.domain.utilisateur.Enseignant;
import tn.iit.stages.domain.utilisateur.Etudiant;
import static tn.iit.stages.domain.RegleMetierException.obligatoire;
import static tn.iit.stages.domain.RegleMetierException.verifier;

/**
 * Entité métier centrale : représente un stage et possède ses éléments de suivi par composition.
 */
public class Stage {

    private final Long id;
    private final String sujet;
    private final Etudiant etudiant;
    private final Entreprise entreprise;
    private Enseignant encadrant;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutStage statut = StatutStage.EN_ATTENTE_AFFECTATION;

    private final List<Reunion> reunions = new ArrayList<>();
    private final List<Observation> observations = new ArrayList<>();
    private final List<Avancement> avancements = new ArrayList<>();
    private final List<Livrable> livrables = new ArrayList<>();
    private final List<EtapeProgression> etapes = new ArrayList<>();

    public Stage(Long id, String sujet, Etudiant etudiant, Entreprise entreprise) {
        this.id = id;
        this.sujet = obligatoire(sujet, "sujet");
        this.etudiant = etudiant;
        this.entreprise = entreprise;
    }

    public void affecterEnseignant(Enseignant enseignant) {
        verifier(enseignant != null, "Enseignant obligatoire");
        verifier(!estCloture(), "Ce stage est clôturé");
        if (this.encadrant != null) {
            this.encadrant.retirerStage(this);
        }
        this.encadrant = enseignant;
        enseignant.ajouterStage(this);
        this.statut = StatutStage.EN_COURS;
    }

    public void definirPeriode(LocalDate debut, LocalDate fin) {
        verifier(periodeCoherente(debut, fin), "La date de fin doit suivre la date de début");
        this.dateDebut = debut;
        this.dateFin = fin;
    }

    public boolean estActif() {
        return statut == StatutStage.EN_COURS;
    }

    public boolean estCloture() {
        return statut == StatutStage.TERMINE || statut == StatutStage.ANNULE;
    }

    public void terminer() {
        verifierActif();
        this.statut = StatutStage.TERMINE;
    }

    public void annuler() {
        verifier(!estCloture(), "Ce stage est déjà clôturé");
        this.statut = StatutStage.ANNULE;
    }

    public EtapeProgression ajouterEtape(String libelle) {
        verifier(!estCloture(), "Ce stage est clôturé");
        EtapeProgression etape = new EtapeProgression(this, obligatoire(libelle, "libellé"));
        etapes.add(etape);
        return etape;
    }

    public Avancement ajouterAvancement(String description, int pourcentage) {
        verifierActif();
        Avancement avancement = new Avancement(this, obligatoire(description, "description"), pourcentage);
        verifier(avancement.estValide(), "Le pourcentage doit être entre 0 et 100");
        avancements.add(avancement);
        return avancement;
    }

    public Livrable ajouterLivrable(String titre, String lien) {
        verifierActif();
        Livrable livrable = new Livrable(this, obligatoire(titre, "titre"), obligatoire(lien, "lien"));
        livrables.add(livrable);
        return livrable;
    }

    public Reunion ajouterReunion(LocalDateTime date, String lieu) {
        verifier(!estCloture(), "Ce stage est clôturé");
        Reunion reunion = new Reunion(this, date, lieu);
        reunions.add(reunion);
        return reunion;
    }

    public void retirerReunion(Reunion reunion) {
        verifier(!reunion.estPassee(), "Impossible d'annuler une réunion passée");
        verifier(observations.stream().noneMatch(o -> reunion.equals(o.getReunion())),
                "Cette réunion possède des observations");
        reunions.remove(reunion);
    }

    public Observation ajouterObservation(String texte, Reunion reunion) {
        verifier(!estCloture(), "Ce stage est clôturé");
        verifier(reunion == null || reunions.contains(reunion), "Réunion étrangère à ce stage");
        Observation observation = new Observation(this, obligatoire(texte, "observation"), reunion);
        observations.add(observation);
        return observation;
    }

    private void verifierActif() {
        verifier(estActif(), "Le stage n'est pas en cours");
    }

    private static boolean periodeCoherente(LocalDate debut, LocalDate fin) {
        return debut != null && fin != null && fin.isAfter(debut);
    }

    public Long getId() { return id; }
    public String getSujet() { return sujet; }
    public Etudiant getEtudiant() { return etudiant; }
    public Entreprise getEntreprise() { return entreprise; }
    public Enseignant getEncadrant() { return encadrant; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public StatutStage getStatut() { return statut; }
    public List<Reunion> getReunions() { return List.copyOf(reunions); }
    public List<Observation> getObservations() { return List.copyOf(observations); }
    public List<Avancement> getAvancements() { return List.copyOf(avancements); }
    public List<Livrable> getLivrables() { return List.copyOf(livrables); }
    public List<EtapeProgression> getEtapes() { return List.copyOf(etapes); }
}
