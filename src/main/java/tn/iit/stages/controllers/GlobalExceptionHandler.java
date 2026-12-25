package tn.iit.stages.controllers;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.iit.stages.exceptions.IntrouvableException;
import tn.iit.stages.exceptions.RegleMetierException;

/**
 * Gestion des erreurs pour l'API REST métier (package {@code controllers}, endpoints {@code /api}).
 * Cloisonné par package pour cohabiter avec le {@code GestionnaireExceptions} de
 * l'authentification ({@code controleurs}/{@code /auth}), qui traduit les mêmes exceptions autrement.
 */
@RestControllerAdvice(basePackages = "tn.iit.stages.controllers")
public class GlobalExceptionHandler {

    @ExceptionHandler(IntrouvableException.class)
    public ProblemDetail introuvable(IntrouvableException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(RegleMetierException.class)
    public ProblemDetail regleMetier(RegleMetierException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integrite(DataIntegrityViolationException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Opération impossible : doublon ou élément encore utilisé");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validation(MethodArgumentNotValidException ex) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> erreurs.put(e.getField(), e.getDefaultMessage()));
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Données invalides");
        p.setProperty("erreurs", erreurs);
        return p;
    }
}
