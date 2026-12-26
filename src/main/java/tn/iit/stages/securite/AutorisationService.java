package tn.iit.stages.securite;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entites.Stage;
import tn.iit.stages.entites.Utilisateur;
import tn.iit.stages.exceptions.IntrouvableException;
import tn.iit.stages.repositories.*;

/** Centralizes API authorization. Controllers never trust an id sent by the client. */
@Service
@Transactional(readOnly = true)
public class AutorisationService {
    private final UtilisateurRepository utilisateurs;
    private final StageRepository stages;
    private final ReunionRepository reunions;
    private final ObservationRepository observations;
    private final AvancementRepository avancements;
    private final LivrableRepository livrables;
    private final EtapeProgressionRepository etapes;
    private final CandidatureRepository candidatures;

    public AutorisationService(UtilisateurRepository utilisateurs, StageRepository stages, ReunionRepository reunions,
            ObservationRepository observations, AvancementRepository avancements, LivrableRepository livrables,
            EtapeProgressionRepository etapes, CandidatureRepository candidatures) {
        this.utilisateurs = utilisateurs; this.stages = stages; this.reunions = reunions;
        this.observations = observations; this.avancements = avancements; this.livrables = livrables; this.etapes = etapes; this.candidatures = candidatures;
    }
    public void admin(Authentication auth) { require(role(auth, "ADMIN")); }
    public void ownOrAdmin(Authentication auth, Long userId) { if (!role(auth, "ADMIN")) require(current(auth).getId().equals(userId)); }
    public void stageRead(Authentication auth, Long id) { Stage s = stage(id); if (!role(auth, "ADMIN")) require(ownsStudent(auth, s) || ownsTeacher(auth, s)); }
    public void stageTeacher(Authentication auth, Long id) { require(role(auth, "ADMIN") || (role(auth, "ENSEIGNANT") && ownsTeacher(auth, stage(id)))); }
    public void stageStudent(Authentication auth, Long id) { require(role(auth, "ADMIN") || (role(auth, "ETUDIANT") && ownsStudent(auth, stage(id)))); }
    public void reunionTeacher(Authentication auth, Long id) { stageTeacher(auth, reunions.findById(id).orElseThrow(() -> new IntrouvableException("Réunion", id)).getStage().getId()); }
    public void observationTeacher(Authentication auth, Long id) { stageTeacher(auth, observations.findById(id).orElseThrow(() -> new IntrouvableException("Observation", id)).getStage().getId()); }
    public void avancementStudent(Authentication auth, Long id) { stageStudent(auth, avancements.findById(id).orElseThrow(() -> new IntrouvableException("Avancement", id)).getStage().getId()); }
    public void livrableStudent(Authentication auth, Long id) { stageStudent(auth, livrables.findById(id).orElseThrow(() -> new IntrouvableException("Livrable", id)).getStage().getId()); }
    public void livrableRead(Authentication auth, Long id) { stageRead(auth, livrables.findById(id).orElseThrow(() -> new IntrouvableException("Livrable", id)).getStage().getId()); }
    public void etapeTeacher(Authentication auth, Long id) { stageTeacher(auth, etapes.findById(id).orElseThrow(() -> new IntrouvableException("Étape", id)).getStage().getId()); }
    public void candidatureStudent(Authentication auth, Long id) { var c = candidatures.findById(id).orElseThrow(() -> new IntrouvableException("Candidature", id)); require(role(auth, "ADMIN") || (role(auth, "ETUDIANT") && c.getEtudiant().getEmail().equalsIgnoreCase(auth.getName()))); }
    private Stage stage(Long id) { return stages.findById(id).orElseThrow(() -> new IntrouvableException("Stage", id)); }
    private Utilisateur current(Authentication auth) { return utilisateurs.findByEmail(auth.getName()).orElseThrow(() -> new AccessDeniedException("Utilisateur authentifié introuvable")); }
    private boolean ownsStudent(Authentication auth, Stage s) { return s.getEtudiant() != null && s.getEtudiant().getEmail().equalsIgnoreCase(auth.getName()); }
    private boolean ownsTeacher(Authentication auth, Stage s) { return s.getEncadrant() != null && s.getEncadrant().getEmail().equalsIgnoreCase(auth.getName()); }
    private boolean role(Authentication auth, String role) { return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role)); }
    private void require(boolean allowed) { if (!allowed) throw new AccessDeniedException("Accès non autorisé à cette ressource"); }
}
