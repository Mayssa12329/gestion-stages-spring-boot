package tn.iit.stages.services;

import static tn.iit.stages.exceptions.RegleMetierException.verifier;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.entites.*;
import tn.iit.stages.exceptions.IntrouvableException;
import tn.iit.stages.repositories.StageRepository;

/** Stages : consultation, création, affectation, modification, suppression. */
@Service
@Transactional
public class StageApiService {
    private final StageRepository stages;
    private final ReferentielApiService referentiel;
    private final StageService stageService;
    private final AdministrateurService administrateurService;

    public StageApiService(StageRepository stages, ReferentielApiService referentiel,
                           StageService stageService, AdministrateurService administrateurService) {
        this.stages = stages;
        this.referentiel = referentiel;
        this.stageService = stageService;
        this.administrateurService = administrateurService;
    }

    public List<StageResponse> stages(Long etudiantId) {
        List<Stage> liste = etudiantId == null ? stages.findAll() : stages.findByEtudiantId(etudiantId);
        return liste.stream().map(StageResponse::of).toList();
    }

    public List<StageResponse> stagesParEncadrant(Long enseignantId) {
        return stages.findByEncadrantId(enseignantId).stream().map(StageResponse::of).toList();
    }

    public StageResponse stage(Long id) {
        return StageResponse.of(chercher(id));
    }

    public StageResponse creer(StageRequest r) {
        Etudiant etudiant = null;
        if (r.etudiantId() != null) {
            etudiant = referentiel.chercherEtudiant(r.etudiantId());
            verifier(!stages.existsByEtudiantAndStatutNotIn(etudiant,
                            List.of(StatutStage.TERMINE, StatutStage.ANNULE)),
                    "Cet étudiant a déjà un stage non clôturé");
        }
        Stage s = new Stage(r.sujet(), etudiant, referentiel.chercherEntreprise(r.entrepriseId()));
        periode(s, r);
        return StageResponse.of(stages.save(s));
    }

    public StageResponse modifier(Long id, StageRequest r) {
        Stage s = chercher(id);
        if (s.getCandidature() == null && r.etudiantId() != null) {
            boolean changed = s.getEtudiant() == null || !s.getEtudiant().getId().equals(r.etudiantId());
            if (changed) {
                Etudiant etu = referentiel.chercherEtudiant(r.etudiantId());
                verifier(!stages.existsByEtudiantAndStatutNotIn(etu,
                                List.of(StatutStage.TERMINE, StatutStage.ANNULE)),
                        "Cet étudiant a déjà un stage non clôturé");
                s.affecterEtudiant(etu);
            }
        }
        Entreprise ent = s.getCandidature() != null ? s.getEntreprise() : referentiel.chercherEntreprise(r.entrepriseId());
        s.modifier(r.sujet(), ent);
        periode(s, r);
        return StageResponse.of(s);
    }

    /** Supprime le stage et tout son suivi. */
    public void supprimer(Long id) {
        Stage s = chercher(id);
        // les observations référencent les réunions : on les supprime d'abord
        s.viderObservations();
        stages.flush();
        stages.delete(s);
    }

    public StageResponse affecter(Long id, Long enseignantId) {
        Stage s = chercher(id);
        administrateurService.affecterEnseignant(s, referentiel.chercherEnseignant(enseignantId));
        return StageResponse.of(s);
    }

    public StageResponse changerStatut(Long id, StatutStage statut) {
        Stage s = chercher(id);
        switch (statut) {
            case TERMINE -> stageService.terminerStage(s);
            case ANNULE -> stageService.annulerStage(s);
            default -> verifier(false, "Statuts autorisés : TERMINE ou ANNULE");
        }
        return StageResponse.of(s);
    }

    public AdministrateurService.StatistiquesStages statistiques() {
        return administrateurService.consulterStatistiques();
    }

    Stage chercher(Long id) {
        return stages.findById(id).orElseThrow(() -> new IntrouvableException("Stage", id));
    }

    private void periode(Stage s, StageRequest r) {
        if (r.dateDebut() != null || r.dateFin() != null) {
            stageService.definirPeriode(s, r.dateDebut(), r.dateFin());
        }
    }
}
