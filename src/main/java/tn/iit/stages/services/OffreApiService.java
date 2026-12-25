package tn.iit.stages.services;

import static tn.iit.stages.exceptions.RegleMetierException.verifier;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.dto.Dtos.*;
import tn.iit.stages.entites.*;
import tn.iit.stages.exceptions.IntrouvableException;
import tn.iit.stages.repositories.CandidatureRepository;
import tn.iit.stages.repositories.OffreStageRepository;

/** Module offres et candidatures. */
@Service
@Transactional
public class OffreApiService {
    private final OffreStageRepository offres;
    private final CandidatureRepository candidatures;
    private final CandidatureService candidatureService;
    private final ReferentielApiService referentiel;

    public OffreApiService(OffreStageRepository offres, CandidatureRepository candidatures,
                           CandidatureService candidatureService, ReferentielApiService referentiel) {
        this.offres = offres;
        this.candidatures = candidatures;
        this.candidatureService = candidatureService;
        this.referentiel = referentiel;
    }

    public List<OffreResponse> offres() {
        return offres.findAll().stream().map(OffreResponse::of).toList();
    }

    public OffreResponse offre(Long id) {
        return OffreResponse.of(chercherOffre(id));
    }

    public OffreResponse creer(OffreRequest r) {
        verifierDate(r.dateLimite());
        OffreStage o = new OffreStage(r.titre(), r.description(), r.dateLimite(),
                referentiel.chercherEntreprise(r.entrepriseId()));
        return OffreResponse.of(offres.save(o));
    }

    public OffreResponse modifier(Long id, OffreRequest r) {
        OffreStage o = chercherOffre(id);
        if (!r.dateLimite().equals(o.getDateLimite())) {
            verifierDate(r.dateLimite());
        }
        o.setTitre(r.titre());
        o.setDescription(r.description());
        o.setDateLimite(r.dateLimite());
        o.setEntreprise(referentiel.chercherEntreprise(r.entrepriseId()));
        return OffreResponse.of(o);
    }

    public OffreResponse fermer(Long id) {
        OffreStage o = chercherOffre(id);
        o.fermer();
        return OffreResponse.of(o);
    }

    /** Refusé si des candidatures existent, pour garder leur historique. */
    public void supprimer(Long id) {
        OffreStage o = chercherOffre(id);
        verifier(!candidatures.existsByOffre(o), "Cette offre a des candidatures : fermez-la plutôt");
        offres.delete(o);
    }

    public List<CandidatureResponse> candidatures(Long etudiantId) {
        List<Candidature> liste = etudiantId == null
                ? candidatures.findAll() : candidatures.findByEtudiantId(etudiantId);
        return liste.stream().map(CandidatureResponse::of).toList();
    }

    public CandidatureResponse postuler(CandidatureRequest r) {
        Candidature c = candidatureService.postuler(referentiel.chercherEtudiant(r.etudiantId()),
                chercherOffre(r.offreId()), r.lienCV());
        return CandidatureResponse.of(c);
    }

    public StageResponse valider(Long id) {
        return StageResponse.of(candidatureService.validerCandidature(chercherCandidature(id)));
    }

    public CandidatureResponse refuser(Long id) {
        Candidature c = chercherCandidature(id);
        candidatureService.refuserCandidature(c);
        return CandidatureResponse.of(c);
    }

    private void verifierDate(LocalDate dateLimite) {
        verifier(!dateLimite.isBefore(LocalDate.now()), "La date limite est déjà passée");
    }

    private OffreStage chercherOffre(Long id) {
        return offres.findById(id).orElseThrow(() -> new IntrouvableException("Offre", id));
    }

    private Candidature chercherCandidature(Long id) {
        return candidatures.findById(id).orElseThrow(() -> new IntrouvableException("Candidature", id));
    }
}
