package tn.iit.stages.dto;

/** Réponse renvoyée après une authentification réussie : le jeton JWT et le rôle de l'acteur. */
public record ReponseAuthentification(String token, String role) {
}
