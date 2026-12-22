package tn.iit.stages.domain.stage;

import java.time.LocalDate;

/**
 * Recommandation associée à une observation de l'enseignant encadrant.
 */
public record Recommandation(String texte, LocalDate date) {
}
