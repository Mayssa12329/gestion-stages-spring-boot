package tn.iit.stages.dto;

/** Profil de l'utilisateur authentifié, reconstitué à partir du jeton JWT. */
public record ReponseProfil(String email, String role) {
}
