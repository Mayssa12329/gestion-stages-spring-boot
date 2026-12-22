package tn.iit.stages.domain.candidature;

import java.time.LocalDate;
import tn.iit.stages.domain.utilisateur.Etudiant;
import static tn.iit.stages.domain.RegleMetierException.obligatoire;
import static tn.iit.stages.domain.RegleMetierException.verifier;

/**
 * Candidature d'un étudiant à une offre de stage.
 */
public class Candidature {

    private final Long id;
    private final LocalDate dateCandidature = LocalDate.now();
    private final Etudiant etudiant;
    private final OffreStage offre;
    private final String lienCV;
    private StatutCandidature statut = StatutCandidature.EN_ATTENTE;

    public Candidature(Long id, Etudiant etudiant, OffreStage offre, String lienCV) {
        this.id = id;
        this.etudiant = etudiant;
        this.offre = offre;
        this.lienCV = obligatoire(lienCV, "lien du CV");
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
