package tn.iit.stages.exceptions;

/**
 * Exception levée lorsqu'une règle métier n'est pas respectée.
 */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }

    public static void verifier(boolean condition, String message) {
        if (!condition) {
            throw new RegleMetierException(message);
        }
    }

    public static String obligatoire(String valeur, String champ) {
        verifier(valeur != null && !valeur.isBlank(), "Champ obligatoire : " + champ);
        return valeur.trim();
    }
}
