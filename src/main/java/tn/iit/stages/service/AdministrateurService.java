package tn.iit.stages.service;

import java.util.List;
import org.springframework.stereotype.Service;
import tn.iit.stages.domain.stage.Stage;
import tn.iit.stages.domain.stage.StatutStage;
import tn.iit.stages.domain.utilisateur.Enseignant;

/**
 * Service métier dédié aux opérations de l'administrateur pédagogique.
 */
@Service
public class AdministrateurService {

    public record StatistiquesStages(long enCours, long termines, long sansEncadrant, long total) { }

    public void affecterEnseignant(Stage stage, Enseignant enseignant) {
        stage.affecterEnseignant(enseignant);
    }

    public StatistiquesStages consulterStatistiques(List<Stage> stages) {
        long enCours = stages.stream().filter(Stage::estActif).count();
        long termines = stages.stream().filter(s -> s.getStatut() == StatutStage.TERMINE).count();
        long sansEncadrant = stages.stream().filter(s -> !s.estCloture() && s.getEncadrant() == null).count();
        return new StatistiquesStages(enCours, termines, sansEncadrant, stages.size());
    }
}
