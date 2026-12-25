package tn.iit.stages.exceptions;

/** Ressource absente : HTTP 404. */
public class IntrouvableException extends RuntimeException {
    public IntrouvableException(String nom, Long id) {
        super(nom + " introuvable : " + id);
    }
}
