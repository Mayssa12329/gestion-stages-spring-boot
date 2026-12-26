package tn.iit.stages.dto;

/** Réponse renvoyée après une authentification réussie : jeton JWT et identité de l'acteur. */
public record ReponseAuthentification(String token, String role, Long id, String nomComplet, String email) {
}
