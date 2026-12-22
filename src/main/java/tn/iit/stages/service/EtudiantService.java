package tn.iit.stages.service;

import java.util.List;
import org.springframework.stereotype.Service;
import tn.iit.stages.domain.RegleMetierException;
import tn.iit.stages.domain.candidature.OffreStage;
import tn.iit.stages.domain.stage.Avancement;
import tn.iit.stages.domain.stage.Livrable;
import tn.iit.stages.domain.stage.Observation;
import tn.iit.stages.domain.stage.Stage;
import tn.iit.stages.domain.stage.StatutStage;
import tn.iit.stages.domain.utilisateur.Etudiant;

/**
 * Service métier dédié aux opérations de l'étudiant stagiaire.
 */
@Service
public class EtudiantService {

    public List<OffreStage> consulterOffresOuvertes(List<OffreStage> offres) {
        return offres.stream()
                .filter(OffreStage::estOuverte)
                .toList();
    }

    public Stage consulterStageActif(Etudiant etudiant) {
        return etudiant.getStages().stream()
                .filter(s -> s.getStatut() != StatutStage.ANNULE)
                .reduce((premier, suivant) -> suivant)
                .orElseThrow(() -> new RegleMetierException("Aucun stage pour cet étudiant"));
    }

    public Avancement declarerAvancement(Etudiant etudiant, String description, int pourcentage) {
        return consulterStageActif(etudiant).ajouterAvancement(description, pourcentage);
    }

    public Livrable deposerLivrable(Etudiant etudiant, String titre, String lien) {
        return consulterStageActif(etudiant).ajouterLivrable(titre, lien);
    }

    public List<Observation> consulterObservations(Etudiant etudiant) {
        return consulterStageActif(etudiant).getObservations();
    }
}
