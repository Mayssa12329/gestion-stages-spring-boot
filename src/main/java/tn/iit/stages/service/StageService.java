package tn.iit.stages.service;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import tn.iit.stages.domain.stage.Avancement;
import tn.iit.stages.domain.stage.Livrable;
import tn.iit.stages.domain.stage.Stage;

/**
 * Service métier transversal pour la gestion du cycle de vie des stages.
 */
@Service
public class StageService {

    public void definirPeriode(Stage stage, LocalDate dateDebut, LocalDate dateFin) {
        stage.definirPeriode(dateDebut, dateFin);
    }

    public Avancement ajouterAvancement(Stage stage, String description, int pourcentage) {
        return stage.ajouterAvancement(description, pourcentage);
    }

    public Livrable ajouterLivrable(Stage stage, String titre, String lien) {
        return stage.ajouterLivrable(titre, lien);
    }

    public void terminerStage(Stage stage) {
        stage.terminer();
    }

    public void annulerStage(Stage stage) {
        stage.annuler();
    }
}
