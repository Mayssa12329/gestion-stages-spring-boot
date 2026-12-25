package tn.iit.stages.controleurs;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.iit.stages.exceptions.RegleMetierException;

/**
 * Traduit les exceptions en réponses HTTP claires.
 *
 * <ul>
 *   <li>{@link RegleMetierException} (ex. identifiants incorrects) → {@code 401 Unauthorized} ;</li>
 *   <li>{@link MethodArgumentNotValidException} (données d'entrée invalides) → {@code 400 Bad Request}.</li>
 * </ul>
 *
 * <p>Limité au package {@code controleurs} (endpoint d'authentification {@code /auth}) afin de
 * ne pas entrer en conflit avec le {@code GlobalExceptionHandler} de l'API REST
 * ({@code controllers}, endpoints {@code /api}) qui traduit les mêmes exceptions
 * avec des codes adaptés à l'API ({@code 409} pour une règle métier).</p>
 */
@RestControllerAdvice(basePackages = "tn.iit.stages.controleurs")
public class GestionnaireExceptions {

    @ExceptionHandler(RegleMetierException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> gererRegleMetier(RegleMetierException exception) {
        return Map.of("erreur", exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> gererValidation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(erreur -> erreur.getDefaultMessage())
                .findFirst()
                .orElse("Requête invalide");
        return Map.of("erreur", message);
    }
}
