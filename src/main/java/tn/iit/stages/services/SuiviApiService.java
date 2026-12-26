package tn.iit.stages.services;

import static tn.iit.stages.exceptions.RegleMetierException.obligatoire;
import static tn.iit.stages.exceptions.RegleMetierException.verifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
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

    private static final Set<String> EXTENSIONS_AUTORISEES = Set.of(".pdf", ".docx", ".doc", ".pptx", ".zip");
    private final Path uploadDir;

    public record FichierTelecharge(Resource resource, String nomFichier, String typeContenu) {}

    public SuiviApiService(StageApiService stageApi, StageService stageService,
                           EnseignantService enseignantService, StageRepository stages,
                           ReunionRepository reunions, ObservationRepository observations,
                           AvancementRepository avancements, LivrableRepository livrables,
                           EtapeProgressionRepository etapes,
                           @Value("${app.upload.dir:uploads}") String uploadDirPath) {
        this.stageApi = stageApi;
        this.stageService = stageService;
        this.enseignantService = enseignantService;
        this.stages = stages;
        this.reunions = reunions;
        this.observations = observations;
        this.avancements = avancements;
        this.livrables = livrables;
        this.etapes = etapes;
        this.uploadDir = Paths.get(uploadDirPath).toAbsolutePath().normalize();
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
        Stage stage = stageApi.chercher(stageId);
        Livrable l = stageService.ajouterLivrable(stage, r.titre(), obligatoire(r.lien(), "lien"));
        associerAvancementSiPresent(stage, l, r.avancementId());
        stages.flush();
        return LivrableResponse.of(l);
    }

    public LivrableResponse ajouterLivrableFichier(Long stageId, String titre, Long avancementId, MultipartFile fichier) {
        verifier(fichier != null && !fichier.isEmpty(), "Veuillez sélectionner un fichier");
        String original = fichier.getOriginalFilename() == null ? "document" : Paths.get(fichier.getOriginalFilename()).getFileName().toString();
        String safeName = original.replaceAll("[^a-zA-Z0-9._-]", "_");
        int dot = safeName.lastIndexOf('.');
        String ext = dot >= 0 ? safeName.substring(dot).toLowerCase() : "";
        verifier(EXTENSIONS_AUTORISEES.contains(ext), "Format non autorisé. Formats acceptés : PDF, DOCX, DOC, PPTX, ZIP");

        Stage stage = stageApi.chercher(stageId);
        String storedName = UUID.randomUUID() + ext;
        try {
            Files.createDirectories(uploadDir);
            Path target = uploadDir.resolve(storedName).normalize();
            verifier(target.startsWith(uploadDir), "Chemin de fichier invalide");
            Files.copy(fichier.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new IllegalStateException("Impossible d'enregistrer le fichier", ex);
        }

        String titreFinal = (titre == null || titre.isBlank()) ? safeName : titre.trim();
        Livrable l = stageService.ajouterLivrable(stage, titreFinal, null);
        l.definirFichier(safeName, storedName, fichier.getContentType() != null ? fichier.getContentType() : "application/octet-stream");
        associerAvancementSiPresent(stage, l, avancementId);
        stages.flush();
        return LivrableResponse.of(l);
    }

    @Transactional(readOnly = true)
    public FichierTelecharge telechargerLivrable(Long id) {
        Livrable l = chercherLivrable(id);
        verifier(l.getCheminStockage() != null && !l.getCheminStockage().isBlank(), "Ce livrable ne contient pas de fichier");
        try {
            Path path = uploadDir.resolve(l.getCheminStockage()).normalize();
            verifier(path.startsWith(uploadDir), "Chemin de fichier invalide");
            Resource resource = new UrlResource(path.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new IntrouvableException("Fichier du livrable", id);
            }
            return new FichierTelecharge(resource, l.getNomFichier() != null ? l.getNomFichier() : "livrable",
                    l.getTypeContenu() != null ? l.getTypeContenu() : "application/octet-stream");
        } catch (IOException ex) {
            throw new IllegalStateException("Impossible de lire le fichier", ex);
        }
    }

    public LivrableResponse modifierLivrable(Long id, LivrableRequest r) {
        Livrable l = chercherLivrable(id);
        l.getStage().verifierModifiable();
        l.modifier(r.titre(), r.lien());
        associerAvancementSiPresent(l.getStage(), l, r.avancementId());
        return LivrableResponse.of(l);
    }

    public void supprimerLivrable(Long id) {
        Livrable l = chercherLivrable(id);
        String stored = l.getCheminStockage();
        l.getStage().retirerLivrable(l);
        if (stored != null && !stored.isBlank()) {
            try {
                Path path = uploadDir.resolve(stored).normalize();
                if (path.startsWith(uploadDir)) Files.deleteIfExists(path);
            } catch (IOException ignored) { }
        }
    }

    private void associerAvancementSiPresent(Stage stage, Livrable livrable, Long avancementId) {
        if (avancementId == null) return;
        Avancement av = chercherAvancement(avancementId);
        verifier(av.getStage().getId().equals(stage.getId()), "Cet avancement n'appartient pas à ce stage");
        livrable.associerAvancement(av);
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
