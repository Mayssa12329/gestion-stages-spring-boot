package tn.iit.stages.dto;

/** Identifiants envoyés par le client au moment de la connexion. */
public record DemandeAuthentification(String email, String motDePasse) {
}
