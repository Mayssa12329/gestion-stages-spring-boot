package tn.iit.stages.services;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.exceptions.RegleMetierException;
import tn.iit.stages.entites.OffreStage;
import tn.iit.stages.entites.StatutOffre;
import tn.iit.stages.entites.Avancement;
import tn.iit.stages.entites.Livrable;
import tn.iit.stages.entites.Observation;
import tn.iit.stages.entites.Stage;
import tn.iit.stages.entites.StatutStage;
import tn.iit.stages.entites.Etudiant;
import tn.iit.stages.repositories.OffreStageRepository;
import tn.iit.stages.repositories.StageRepository;

/**
 * Service métier dédié aux opérations de l'étudiant stagiaire.
 * S'appuie sur les repositories Spring Data JPA pour la persistance.
 */
@Service
@Transactional
public class EtudiantService {

    private final OffreStageRepository offreStageRepository;
    private final StageRepository stageRepository;

    public EtudiantService(OffreStageRepository offreStageRepository, StageRepository stageRepository) {
        this.offreStageRepository = offreStageRepository;
        this.stageRepository = stageRepository;
    }

    @Transactional(readOnly = true)
    public List<OffreStage> consulterOffresOuvertes() {
        return offreStageRepository.findByStatutAndDateLimiteGreaterThanEqual(StatutOffre.OUVERTE, LocalDate.now());
    }

    @Transactional(readOnly = true)
    public Stage consulterStageActif(Etudiant etudiant) {
        return stageRepository.findFirstByEtudiantAndStatutNotOrderByIdDesc(etudiant, StatutStage.ANNULE)
                .orElseThrow(() -> new RegleMetierException("Aucun stage pour cet étudiant"));
    }

    public Avancement declarerAvancement(Etudiant etudiant, String description, int pourcentage) {
        return consulterStageActif(etudiant).ajouterAvancement(description, pourcentage);
    }

    public Livrable deposerLivrable(Etudiant etudiant, String titre, String lien) {
        return consulterStageActif(etudiant).ajouterLivrable(titre, lien);
    }

    @Transactional(readOnly = true)
    public List<Observation> consulterObservations(Etudiant etudiant) {
        return consulterStageActif(etudiant).getObservations();
    }
}
