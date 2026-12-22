package tn.iit.stages.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tn.iit.stages.domain.RegleMetierException;
import tn.iit.stages.domain.candidature.Candidature;
import tn.iit.stages.domain.candidature.OffreStage;
import tn.iit.stages.domain.entreprise.Entreprise;
import tn.iit.stages.domain.stage.EtapeProgression;
import tn.iit.stages.domain.stage.Observation;
import tn.iit.stages.domain.stage.Reunion;
import tn.iit.stages.domain.stage.Stage;
import tn.iit.stages.domain.stage.StatutStage;
import tn.iit.stages.domain.utilisateur.Enseignant;
import tn.iit.stages.domain.utilisateur.Etudiant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class StageServiceTest {

    @Autowired
    private AdministrateurService adminService;

    @Autowired
    private CandidatureService candidatureService;

    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private EnseignantService enseignantService;

    @Autowired
    private StageService stageService;

    @Test
    void doitRespecterCycleDeVieEtReglesMetierDuStage() {
        Etudiant etudiant = new Etudiant(1L, "Test", "Nour", "nour@iit.tn", "1234", "GL", "3A");
        Enseignant enseignant = new Enseignant(2L, "Prof", "Hichem", "hichem@iit.tn", "1234", "Java");
        Entreprise entreprise = new Entreprise(1L, "Vermeg", "Lac", "Fintech", "rh@vermeg.tn");
        OffreStage offre = new OffreStage(1L, "Stage Java", "Spring Boot", LocalDate.now().plusDays(20), entreprise);

        Candidature candidature = candidatureService.postuler(1L, etudiant, offre, "cv.pdf");
        Stage stage = candidatureService.validerCandidature(1L, candidature);

        assertThat(stage.getStatut()).isEqualTo(StatutStage.EN_ATTENTE_AFFECTATION);
        assertThatThrownBy(() -> etudiantService.declarerAvancement(etudiant, "Init", 10))
                .isInstanceOf(RegleMetierException.class);

        adminService.affecterEnseignant(stage, enseignant);
        assertThat(stage.getStatut()).isEqualTo(StatutStage.EN_COURS);

        stageService.definirPeriode(stage, LocalDate.now(), LocalDate.now().plusMonths(4));
        var avancement = etudiantService.declarerAvancement(etudiant, "Couche métier prête", 40);
        assertThat(avancement.getPourcentage()).isEqualTo(40);

        assertThatThrownBy(() -> etudiantService.declarerAvancement(etudiant, "Invalide", 120))
                .isInstanceOf(RegleMetierException.class);

        Reunion reunion = enseignantService.planifierReunion(
                enseignant, stage, LocalDateTime.now().plusDays(5), "Salle B2");
        Observation obs = enseignantService.ajouterObservation(enseignant, stage, "Bon avancement", reunion);
        enseignantService.ajouterRecommandation(enseignant, obs, "Compléter les tests");
        EtapeProgression etape = enseignantService.ajouterEtape(enseignant, stage, "Conception");
        enseignantService.validerEtape(enseignant, etape);

        assertThat(etape.isValidee()).isTrue();
        assertThat(etudiantService.consulterObservations(etudiant)).hasSize(1);
        assertThat(adminService.consulterStatistiques(List.of(stage)).enCours()).isEqualTo(1);

        stageService.terminerStage(stage);
        assertThat(stage.getStatut()).isEqualTo(StatutStage.TERMINE);
    }
}
