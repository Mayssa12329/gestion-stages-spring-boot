package tn.iit.stages.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.exceptions.RegleMetierException;
import tn.iit.stages.entites.Candidature;
import tn.iit.stages.entites.OffreStage;
import tn.iit.stages.entites.Entreprise;
import tn.iit.stages.entites.Avancement;
import tn.iit.stages.entites.EtapeProgression;
import tn.iit.stages.entites.Observation;
import tn.iit.stages.entites.Reunion;
import tn.iit.stages.entites.Stage;
import tn.iit.stages.entites.StatutStage;
import tn.iit.stages.entites.Enseignant;
import tn.iit.stages.entites.Etudiant;
import tn.iit.stages.repositories.CandidatureRepository;
import tn.iit.stages.repositories.EnseignantRepository;
import tn.iit.stages.repositories.EntrepriseRepository;
import tn.iit.stages.repositories.EtudiantRepository;
import tn.iit.stages.repositories.OffreStageRepository;
import tn.iit.stages.repositories.StageRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test de persistance et d'intégration de la couche métier.
 *
 * <p>Le contexte Spring complet est chargé et s'appuie sur la base PostgreSQL
 * dédiée aux tests (voir {@code src/test/resources/application.properties}).
 * Chaque test s'exécute dans une transaction annulée à la fin (rollback), ce
 * qui garantit l'isolation et ne laisse aucune donnée en base.</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class StageServiceTest {

    @Autowired private AdministrateurService adminService;
    @Autowired private CandidatureService candidatureService;
    @Autowired private EtudiantService etudiantService;
    @Autowired private EnseignantService enseignantService;
    @Autowired private StageService stageService;

    @Autowired private EtudiantRepository etudiantRepository;
    @Autowired private EnseignantRepository enseignantRepository;
    @Autowired private EntrepriseRepository entrepriseRepository;
    @Autowired private OffreStageRepository offreStageRepository;
    @Autowired private CandidatureRepository candidatureRepository;
    @Autowired private StageRepository stageRepository;

    @Test
    @DisplayName("Persistence et règles métier : candidature -> affectation -> suivi -> clôture")
    void doitPersisterEtRespecterLeCycleDeVieDuStage() {
        // --- 1. Les acteurs sont persistés (les identifiants sont générés en base) ---
        Etudiant etudiant = etudiantRepository.save(
                new Etudiant("Test", "Nour", "nour@iit.tn", "1234", "GL", "3A"));
        Enseignant enseignant = enseignantRepository.save(
                new Enseignant("Prof", "Hichem", "hichem@iit.tn", "1234", "Java"));
        Entreprise entreprise = entrepriseRepository.save(
                new Entreprise("Vermeg", "Lac", "Fintech", "rh@vermeg.tn"));
        OffreStage offre = offreStageRepository.save(
                new OffreStage("Stage Java", "Spring Boot", LocalDate.now().plusDays(20), entreprise));

        assertThat(etudiant.getId()).isNotNull();
        assertThat(offreStageRepository.findByNomEntreprise("Vermeg")).containsExactly(offre);

        // --- 2. Candidature puis validation => création du stage ---
        Candidature candidature = candidatureService.postuler(etudiant, offre, "cv.pdf");
        assertThat(candidatureRepository.findByEtudiantId(etudiant.getId())).hasSize(1);
        assertThatThrownBy(() -> candidatureService.postuler(etudiant, offre, "cv2.pdf"))
                .isInstanceOf(RegleMetierException.class);

        Stage stage = candidatureService.validerCandidature(candidature);
        assertThat(stage.getId()).isNotNull();
        assertThat(stage.getStatut()).isEqualTo(StatutStage.EN_ATTENTE_AFFECTATION);

        // Un stage non démarré n'accepte pas encore d'avancement
        assertThatThrownBy(() -> etudiantService.declarerAvancement(etudiant, "Init", 10))
                .isInstanceOf(RegleMetierException.class);

        // --- 3. Affectation de l'encadrant => passage EN_COURS ---
        adminService.affecterEnseignant(stage, enseignant);
        assertThat(stage.getStatut()).isEqualTo(StatutStage.EN_COURS);

        stageService.definirPeriode(stage, LocalDate.now(), LocalDate.now().plusMonths(4));
        Avancement avancement = etudiantService.declarerAvancement(etudiant, "Couche métier prête", 40);
        assertThat(avancement.getPourcentage()).isEqualTo(40);
        assertThatThrownBy(() -> etudiantService.declarerAvancement(etudiant, "Invalide", 120))
                .isInstanceOf(RegleMetierException.class);

        // --- 4. Suivi pédagogique par l'enseignant ---
        Reunion reunion = enseignantService.planifierReunion(
                enseignant, stage, LocalDateTime.now().plusDays(5), "Salle B2");
        Observation observation = enseignantService.ajouterObservation(
                enseignant, stage, "Bon avancement", reunion);
        enseignantService.ajouterRecommandation(enseignant, observation, "Compléter les tests");
        EtapeProgression etape = enseignantService.ajouterEtape(enseignant, stage, "Conception");
        enseignantService.validerEtape(enseignant, etape);

        assertThat(etape.isValidee()).isTrue();
        assertThat(etudiantService.consulterObservations(etudiant)).hasSize(1);

        // --- 5. Statistiques calculées directement en base ---
        AdministrateurService.StatistiquesStages statistiques = adminService.consulterStatistiques();
        assertThat(statistiques.enCours()).isEqualTo(1);
        assertThat(statistiques.sansEncadrant()).isZero();
        assertThat(statistiques.total()).isEqualTo(1);

        // --- 6. Clôture du stage ---
        stageService.terminerStage(stage);
        assertThat(stage.getStatut()).isEqualTo(StatutStage.TERMINE);
        assertThat(stageRepository.countByStatut(StatutStage.TERMINE)).isEqualTo(1);
    }
}
