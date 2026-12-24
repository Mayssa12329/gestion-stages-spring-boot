package tn.iit.stages.entites;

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
import jakarta.persistence.Table;
import java.time.LocalDate;
import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;
import static tn.iit.stages.exceptions.RegleMetierException.verifier;

/**
 * Candidature d'un étudiant à une offre de stage.
 * Deux relations N-1 : vers {@link Etudiant} et vers {@link OffreStage}.
 */
@Entity
@Table(name = "candidature")
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_candidature", nullable = false)
    private LocalDate dateCandidature;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private OffreStage offre;

    @Column(name = "lien_cv", nullable = false, length = 255)
    private String lienCV;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutCandidature statut = StatutCandidature.EN_ATTENTE;

    /** Constructeur sans argument requis par JPA. */
    protected Candidature() {
    }

    public Candidature(Etudiant etudiant, OffreStage offre, String lienCV) {
        this.etudiant = etudiant;
        this.offre = offre;
        this.lienCV = obligatoire(lienCV, "lien du CV");
        this.dateCandidature = LocalDate.now();
    }

    public boolean estEnAttente() {
        return statut == StatutCandidature.EN_ATTENTE;
    }

    public void accepter() {
        traiter(StatutCandidature.ACCEPTEE);
    }

    public void refuser() {
        traiter(StatutCandidature.REFUSEE);
    }

    private void traiter(StatutCandidature decision) {
        verifier(estEnAttente(), "Candidature déjà traitée");
        this.statut = decision;
    }

    public Long getId() { return id; }
    public LocalDate getDateCandidature() { return dateCandidature; }
    public Etudiant getEtudiant() { return etudiant; }
    public OffreStage getOffre() { return offre; }
    public String getLienCV() { return lienCV; }
    public StatutCandidature getStatut() { return statut; }
}
