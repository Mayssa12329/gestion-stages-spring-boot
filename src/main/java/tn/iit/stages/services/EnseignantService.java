package tn.iit.stages.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entites.EtapeProgression;
import tn.iit.stages.entites.Observation;
import tn.iit.stages.entites.Recommandation;
import tn.iit.stages.entites.Reunion;
import tn.iit.stages.entites.Stage;
import tn.iit.stages.entites.StatutStage;
import tn.iit.stages.entites.Enseignant;
import tn.iit.stages.entites.Etudiant;
import tn.iit.stages.repositories.StageRepository;
import static tn.iit.stages.exceptions.RegleMetierException.verifier;

/**
 * Service métier dédié au suivi pédagogique par l'enseignant encadrant.
 *
 * <p>Les entités reçues sont gérées par la transaction courante : les
 * modifications sont persistées automatiquement à la validation de la
 * transaction (« dirty checking »), sans appel explicite à {@code save}.</p>
 */
@Service
@Transactional
public class EnseignantService {

    private final StageRepository stageRepository;

    public EnseignantService(StageRepository stageRepository) {
        this.stageRepository = stageRepository;
    }

    @Transactional(readOnly = true)
    public List<Etudiant> consulterEtudiantsAffectes(Enseignant enseignant) {
        return stageRepository.findByEncadrantId(enseignant.getId()).stream()
                .filter(s -> s.getStatut() != StatutStage.ANNULE)
                .map(Stage::getEtudiant)
                .distinct()
                .toList();
    }

    public Reunion planifierReunion(Enseignant enseignant, Stage stage, LocalDateTime date, String lieu) {
        verifierEncadrement(enseignant, stage);
        return stage.ajouterReunion(date, lieu);
    }

    public void modifierReunion(Enseignant enseignant, Reunion reunion, LocalDateTime nouvelleDate, String nouveauLieu) {
        verifierEncadrement(enseignant, reunion.getStage());
        reunion.reprogrammer(nouvelleDate, nouveauLieu);
    }

    public void annulerReunion(Enseignant enseignant, Reunion reunion) {
        Stage stage = reunion.getStage();
        verifierEncadrement(enseignant, stage);
        stage.retirerReunion(reunion);
    }

    public Observation ajouterObservation(Enseignant enseignant, Stage stage, String texte, Reunion reunion) {
        verifierEncadrement(enseignant, stage);
        return stage.ajouterObservation(texte, reunion);
    }

    public Recommandation ajouterRecommandation(Enseignant enseignant, Observation observation, String texte) {
        verifierEncadrement(enseignant, observation.getStage());
        return observation.ajouterRecommandation(texte);
    }

    public EtapeProgression ajouterEtape(Enseignant enseignant, Stage stage, String libelle) {
        verifierEncadrement(enseignant, stage);
        return stage.ajouterEtape(libelle);
    }

    public void validerEtape(Enseignant enseignant, EtapeProgression etape) {
        verifierEncadrement(enseignant, etape.getStage());
        etape.valider();
    }

    private void verifierEncadrement(Enseignant enseignant, Stage stage) {
        Enseignant encadrant = stage.getEncadrant();
        verifier(encadrant != null && Objects.equals(encadrant.getId(), enseignant.getId()),
                "Vous n'encadrez pas ce stage");
        verifier(!stage.estCloture(), "Ce stage est clôturé");
    }
}
