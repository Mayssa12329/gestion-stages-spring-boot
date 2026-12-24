package tn.iit.stages.services;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entites.Candidature;
import tn.iit.stages.entites.OffreStage;
import tn.iit.stages.entites.Stage;
import tn.iit.stages.entites.StatutStage;
import tn.iit.stages.entites.Etudiant;
import tn.iit.stages.repositories.CandidatureRepository;
import tn.iit.stages.repositories.StageRepository;
import static tn.iit.stages.exceptions.RegleMetierException.verifier;

/**
 * Service métier gérant le dépôt et la validation des candidatures.
 */
@Service
@Transactional
public class CandidatureService {

    /** Statuts correspondant à un stage clôturé. */
    private static final List<StatutStage> STATUTS_CLOTURES =
            List.of(StatutStage.TERMINE, StatutStage.ANNULE);

    private final CandidatureRepository candidatureRepository;
    private final StageRepository stageRepository;

    public CandidatureService(CandidatureRepository candidatureRepository, StageRepository stageRepository) {
        this.candidatureRepository = candidatureRepository;
        this.stageRepository = stageRepository;
    }

    public Candidature postuler(Etudiant etudiant, OffreStage offre, String lienCV) {
        verifier(offre.estOuverte(), "Cette offre n'est plus ouverte");
        verifier(!candidatureRepository.existsByEtudiantAndOffre(etudiant, offre),
                "Vous avez déjà postulé à cette offre");

        Candidature candidature = new Candidature(etudiant, offre, lienCV);
        offre.ajouterCandidature(candidature);
        return candidatureRepository.save(candidature);
    }

    public Stage validerCandidature(Candidature candidature) {
        Etudiant etudiant = candidature.getEtudiant();
        verifier(!stageRepository.existsByEtudiantAndStatutNotIn(etudiant, STATUTS_CLOTURES),
                "Cet étudiant a déjà un stage non clôturé");

        candidature.accepter();
        OffreStage offre = candidature.getOffre();
        return stageRepository.save(new Stage(offre.getTitre(), etudiant, offre.getEntreprise()));
    }

    public void refuserCandidature(Candidature candidature) {
        candidature.refuser();
    }
}
