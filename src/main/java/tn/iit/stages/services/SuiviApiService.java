package tn.iit.stages.services;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.entites.*;
import tn.iit.stages.exceptions.IntrouvableException;
import tn.iit.stages.repositories.*;

/**
 * Réunions, observations, avancements, livrables et étapes.
 * Sans authentification, on agit au nom de l'encadrant du stage.
 */
@Service
@Transactional
public class SuiviApiService {
    private final StageApiService stageApi;
    private final StageService stageService;
    private final EnseignantService enseignantService;
    private final StageRepository stages;
    private final ReunionRepository reunions;
    private final ObservationRepository observations;
    private final AvancementRepository avancements;
    private final LivrableRepository livrables;
    private final EtapeProgressionRepository etapes;

    public SuiviApiService(StageApiService stageApi, StageService stageService,
                           EnseignantService enseignantService, StageRepository stages,
                           ReunionRepository reunions, ObservationRepository observations,
                           AvancementRepository avancements, LivrableRepository livrables,
                           EtapeProgressionRepository etapes) {
        this.stageApi = stageApi;
        this.stageService = stageService;
        this.enseignantService = enseignantService;
        this.stages = stages;
        this.reunions = reunions;
        this.observations = observations;
        this.avancements = avancements;
        this.livrables = livrables;
        this.etapes = etapes;
    }

    // ----- Réunions -----
    public List<ReunionResponse> reunions(Long stageId) {
        return stageApi.chercher(stageId).getReunions().stream().map(ReunionResponse::of).toList();
    }

    public ReunionResponse ajouterReunion(Long stageId, ReunionRequest r) {
        Stage s = stageApi.chercher(stageId);
        Reunion reunion = enseignantService.planifierReunion(s.getEncadrant(), s, r.date(), r.lieu());
        reunion.setCompteRendu(r.compteRendu());
        stages.flush(); // pour obtenir l'identifiant généré
        return ReunionResponse.of(reunion);
    }

    public ReunionResponse modifierReunion(Long id, ReunionRequest r) {
        Reunion reunion = chercherReunion(id);
        // une réunion passée garde sa date et son lieu, mais accepte un compte rendu
        boolean replanifiee = !Objects.equals(reunion.getDate(), r.date())
                || !Objects.equals(reunion.getLieu(), r.lieu());
        if (replanifiee) {
            enseignantService.modifierReunion(reunion.getStage().getEncadrant(), reunion, r.date(), r.lieu());
        } else {
            reunion.getStage().verifierModifiable();
        }
        reunion.setCompteRendu(r.compteRendu());
        return ReunionResponse.of(reunion);
    }

    public void supprimerReunion(Long id) {
        Reunion reunion = chercherReunion(id);
        enseignantService.annulerReunion(reunion.getStage().getEncadrant(), reunion);
    }

    // ----- Observations et recommandations -----
    public List<ObservationResponse> observations(Long stageId) {
        return stageApi.chercher(stageId).getObservations().stream().map(ObservationResponse::of).toList();
    }

    public ObservationResponse ajouterObservation(Long stageId, ObservationRequest r) {
        Stage s = stageApi.chercher(stageId);
        Reunion reunion = r.reunionId() == null ? null : chercherReunion(r.reunionId());
        Observation o = enseignantService.ajouterObservation(s.getEncadrant(), s, r.texte(), reunion);
        stages.flush();
        return ObservationResponse.of(o);
    }

    public ObservationResponse modifierObservation(Long id, ObservationRequest r) {
        Observation o = chercherObservation(id);
        o.getStage().verifierModifiable();
        o.modifier(r.texte());
        return ObservationResponse.of(o);
    }

    public void supprimerObservation(Long id) {
        Observation o = chercherObservation(id);
        o.getStage().retirerObservation(o);
    }

    public ObservationResponse recommander(Long observationId, RecommandationRequest r) {
        Observation o = chercherObservation(observationId);
        enseignantService.ajouterRecommandation(o.getStage().getEncadrant(), o, r.texte());
        stages.flush();
        return ObservationResponse.of(o);
    }

    public void supprimerRecommandation(Long observationId, Long id) {
        Observation o = chercherObservation(observationId);
        o.getStage().verifierModifiable();
        if (!o.retirerRecommandation(id)) {
            throw new IntrouvableException("Recommandation", id);
        }
    }

    // ----- Avancements -----
    public List<AvancementResponse> avancements(Long stageId) {
        return stageApi.chercher(stageId).getAvancements().stream().map(AvancementResponse::of).toList();
    }

    public AvancementResponse ajouterAvancement(Long stageId, AvancementRequest r) {
        Avancement a = stageService.ajouterAvancement(stageApi.chercher(stageId),
                r.description(), r.pourcentage());
        stages.flush();
        return AvancementResponse.of(a);
    }

    public AvancementResponse modifierAvancement(Long id, AvancementRequest r) {
        Avancement a = chercherAvancement(id);
        a.getStage().verifierModifiable();
        a.modifier(r.description(), r.pourcentage());
        return AvancementResponse.of(a);
    }

    public void supprimerAvancement(Long id) {
        Avancement a = chercherAvancement(id);
        a.getStage().retirerAvancement(a);
    }

    // ----- Livrables -----
    public List<LivrableResponse> livrables(Long stageId) {
        return stageApi.chercher(stageId).getLivrables().stream().map(LivrableResponse::of).toList();
    }

    public LivrableResponse ajouterLivrable(Long stageId, LivrableRequest r) {
        Livrable l = stageService.ajouterLivrable(stageApi.chercher(stageId), r.titre(), r.lien());
        stages.flush();
        return LivrableResponse.of(l);
    }

    public LivrableResponse modifierLivrable(Long id, LivrableRequest r) {
        Livrable l = chercherLivrable(id);
        l.getStage().verifierModifiable();
        l.modifier(r.titre(), r.lien());
        return LivrableResponse.of(l);
    }

    public void supprimerLivrable(Long id) {
        Livrable l = chercherLivrable(id);
        l.getStage().retirerLivrable(l);
    }

    // ----- Étapes de progression -----
    public List<EtapeResponse> etapes(Long stageId) {
        return stageApi.chercher(stageId).getEtapes().stream().map(EtapeResponse::of).toList();
    }

    public EtapeResponse ajouterEtape(Long stageId, EtapeRequest r) {
        Stage s = stageApi.chercher(stageId);
        EtapeProgression e = enseignantService.ajouterEtape(s.getEncadrant(), s, r.libelle());
        stages.flush();
        return EtapeResponse.of(e);
    }

    public EtapeResponse modifierEtape(Long id, EtapeRequest r) {
        EtapeProgression e = chercherEtape(id);
        e.getStage().verifierModifiable();
        e.renommer(r.libelle());
        return EtapeResponse.of(e);
    }

    public EtapeResponse validerEtape(Long id) {
        EtapeProgression e = chercherEtape(id);
        enseignantService.validerEtape(e.getStage().getEncadrant(), e);
        return EtapeResponse.of(e);
    }

    public void supprimerEtape(Long id) {
        EtapeProgression e = chercherEtape(id);
        e.getStage().retirerEtape(e);
    }

    private Reunion chercherReunion(Long id) {
        return reunions.findById(id).orElseThrow(() -> new IntrouvableException("Réunion", id));
    }

    private Observation chercherObservation(Long id) {
        return observations.findById(id).orElseThrow(() -> new IntrouvableException("Observation", id));
    }

    private Avancement chercherAvancement(Long id) {
        return avancements.findById(id).orElseThrow(() -> new IntrouvableException("Avancement", id));
    }

    private Livrable chercherLivrable(Long id) {
        return livrables.findById(id).orElseThrow(() -> new IntrouvableException("Livrable", id));
    }

    private EtapeProgression chercherEtape(Long id) {
        return etapes.findById(id).orElseThrow(() -> new IntrouvableException("Étape", id));
    }
}
