package tn.iit.stages.service;

import org.springframework.stereotype.Service;
import tn.iit.stages.domain.candidature.Candidature;
import tn.iit.stages.domain.candidature.OffreStage;
import tn.iit.stages.domain.stage.Stage;
import tn.iit.stages.domain.utilisateur.Etudiant;
import static tn.iit.stages.domain.RegleMetierException.verifier;

/**
 * Service métier gérant le dépôt et la validation des candidatures.
 */
@Service
public class CandidatureService {

    public Candidature postuler(Long idCandidature, Etudiant etudiant, OffreStage offre, String lienCV) {
        verifier(offre.estOuverte(), "Cette offre n'est plus ouverte");
        verifier(etudiant.getCandidatures().stream().noneMatch(c -> c.getOffre().equals(offre)),
                "Vous avez déjà postulé à cette offre");

        Candidature candidature = new Candidature(idCandidature, etudiant, offre, lienCV);
        etudiant.ajouterCandidature(candidature);
        offre.ajouterCandidature(candidature);
        return candidature;
    }

    public Stage validerCandidature(Long idStage, Candidature candidature) {
        Etudiant etudiant = candidature.getEtudiant();
        verifier(!etudiant.aUnStageNonCloture(), "Cet étudiant a déjà un stage non clôturé");

        candidature.accepter();
        OffreStage offre = candidature.getOffre();
        Stage stage = new Stage(idStage, offre.getTitre(), etudiant, offre.getEntreprise());
        etudiant.ajouterStage(stage);
        offre.getEntreprise().ajouterStage(stage);
        return stage;
    }

    public void refuserCandidature(Candidature candidature) {
        candidature.refuser();
    }
}
