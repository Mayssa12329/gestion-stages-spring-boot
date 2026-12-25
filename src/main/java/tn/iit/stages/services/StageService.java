package tn.iit.stages.services;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entites.Avancement;
import tn.iit.stages.entites.Livrable;
import tn.iit.stages.entites.Stage;

/**
 * Service métier transversal pour la gestion du cycle de vie des stages.
 *
 * <p>Le {@link Stage} reçu est une entité gérée par la transaction courante :
 * ses modifications (et celles de ses enfants en cascade) sont persistées
 * automatiquement à la validation de la transaction (« dirty checking »),
 * sans appel explicite à {@code save}.</p>
 */
@Service
@Transactional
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
