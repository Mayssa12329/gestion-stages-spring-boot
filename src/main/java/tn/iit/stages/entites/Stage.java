package tn.iit.stages.entites;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;
import static tn.iit.stages.exceptions.RegleMetierException.verifier;

/**
 * Entité métier centrale : représente un stage et possède ses éléments de suivi
 * par composition (relation 1-N avec cascade totale).
 */
@Entity
@Table(name = "stage")
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String sujet;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidature_id", unique = true)
    private Candidature candidature;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id")
    private Enseignant encadrant;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutStage statut = StatutStage.EN_ATTENTE_AFFECTATION;

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reunion> reunions = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Avancement> avancements = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Livrable> livrables = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EtapeProgression> etapes = new ArrayList<>();

    /** Constructeur sans argument requis par JPA. */
    protected Stage() {
    }

    public Stage(Candidature candidature) {
        verifier(candidature != null, "Candidature obligatoire");
        this.candidature = candidature;
        this.sujet = obligatoire(candidature.getOffre().getTitre(), "sujet");
        this.etudiant = candidature.getEtudiant();
        this.entreprise = candidature.getOffre().getEntreprise();
    }

    public Stage(String sujet, Etudiant etudiant, Entreprise entreprise) {
        this.sujet = obligatoire(sujet, "sujet");
        this.etudiant = etudiant;
        this.entreprise = entreprise;
    }

    public void affecterEtudiant(Etudiant etudiant) {
        verifier(etudiant != null, "Étudiant obligatoire");
        verifier(!estCloture(), "Ce stage est clôturé");
        this.etudiant = etudiant;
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
        Livrable livrable = new Livrable(this, obligatoire(titre, "titre"), lien);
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

    public void modifier(String sujet, Entreprise entreprise) {
        verifierModifiable();
        this.sujet = obligatoire(sujet, "sujet");
        this.entreprise = entreprise;
    }

    public void verifierModifiable() {
        verifier(!estCloture(), "Ce stage est clôturé");
    }

    public void retirerObservation(Observation observation) {
        verifierModifiable();
        observations.remove(observation);
    }

    /** Utilisé avant la suppression du stage : les observations référencent les réunions. */
    public void viderObservations() {
        observations.clear();
    }

    public void retirerAvancement(Avancement avancement) {
        verifierModifiable();
        for (Livrable l : livrables) {
            if (avancement.equals(l.getAvancement())) {
                l.associerAvancement(null);
            }
        }
        avancements.remove(avancement);
    }

    public void retirerLivrable(Livrable livrable) {
        verifierModifiable();
        livrables.remove(livrable);
    }

    public void retirerEtape(EtapeProgression etape) {
        verifierModifiable();
        etapes.remove(etape);
    }

    private void verifierActif() {
        verifier(estActif(), "Le stage n'est pas en cours");
    }

    private static boolean periodeCoherente(LocalDate debut, LocalDate fin) {
        return debut != null && fin != null && fin.isAfter(debut);
    }

    public Long getId() { return id; }
    public String getSujet() { return sujet; }
    public Candidature getCandidature() { return candidature; }
    public OffreStage getOffre() { return candidature == null ? null : candidature.getOffre(); }
    public Etudiant getEtudiant() { return candidature != null ? candidature.getEtudiant() : etudiant; }
    public Entreprise getEntreprise() { return candidature != null ? candidature.getOffre().getEntreprise() : entreprise; }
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
