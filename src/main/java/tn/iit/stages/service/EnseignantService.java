package tn.iit.stages.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import tn.iit.stages.domain.stage.*;
import tn.iit.stages.domain.utilisateur.Enseignant;
import tn.iit.stages.domain.utilisateur.Etudiant;
import static tn.iit.stages.domain.RegleMetierException.verifier;

/**
 * Service métier dédié au suivi pédagogique par l'enseignant encadrant.
 */
@Service
public class EnseignantService {

    public List<Etudiant> consulterEtudiantsAffectes(Enseignant enseignant) {
        return enseignant.getStages().stream()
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
        verifierEncadrement(enseignant, reunion.getStage());
        reunion.getStage().retirerReunion(reunion);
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
        verifier(enseignant.equals(stage.getEncadrant()), "Vous n'encadrez pas ce stage");
        verifier(!stage.estCloture(), "Ce stage est clôturé");
    }
}
