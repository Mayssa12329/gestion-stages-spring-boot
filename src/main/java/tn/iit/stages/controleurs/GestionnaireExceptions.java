package tn.iit.stages.controleurs;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.iit.stages.exceptions.RegleMetierException;

/**
 * Traduit les exceptions métier en réponses HTTP claires.
 *
 * <p>Une authentification refusée (email inconnu ou mot de passe erroné) renvoie
 * ainsi {@code 401 Unauthorized} au lieu d'une erreur serveur.</p>
 */
@RestControllerAdvice
public class GestionnaireExceptions {

    @ExceptionHandler(RegleMetierException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> gererRegleMetier(RegleMetierException exception) {
        return Map.of("erreur", exception.getMessage());
    }
}
