package tn.iit.stages.dto;

/** Profil de l'utilisateur authentifié, reconstitué à partir du jeton JWT et de la base. */
public record ReponseProfil(Long id, String nomComplet, String email, String role) {
}
