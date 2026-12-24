package tn.iit.stages.services;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entites.Stage;
import tn.iit.stages.entites.StatutStage;
import tn.iit.stages.entites.Enseignant;
import tn.iit.stages.repositories.StageRepository;

/**
 * Service métier dédié aux opérations de l'administrateur pédagogique.
 */
@Service
@Transactional
public class AdministrateurService {

    /** Statuts correspondant à un stage non clôturé. */
    private static final List<StatutStage> STATUTS_OUVERTS =
            List.of(StatutStage.EN_ATTENTE_AFFECTATION, StatutStage.EN_COURS);

    private final StageRepository stageRepository;

    public AdministrateurService(StageRepository stageRepository) {
        this.stageRepository = stageRepository;
    }

    public record StatistiquesStages(long enCours, long termines, long sansEncadrant, long total) { }

    public void affecterEnseignant(Stage stage, Enseignant enseignant) {
        stage.affecterEnseignant(enseignant);
    }

    @Transactional(readOnly = true)
    public StatistiquesStages consulterStatistiques() {
        long enCours = stageRepository.countByStatut(StatutStage.EN_COURS);
        long termines = stageRepository.countByStatut(StatutStage.TERMINE);
        long sansEncadrant = stageRepository.countByEncadrantIsNullAndStatutIn(STATUTS_OUVERTS);
        return new StatistiquesStages(enCours, termines, sansEncadrant, stageRepository.count());
    }
}
