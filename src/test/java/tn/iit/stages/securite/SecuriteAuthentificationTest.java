package tn.iit.stages.securite;

import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.stages.entites.Etudiant;
import tn.iit.stages.repositories.UtilisateurRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test d'intégration de la sécurité JWT (chaîne de filtres Spring Security réelle).
 *
 * <p>Vérifie la connexion ({@code POST /auth/login}) : contrôle des identifiants
 * et de l'entrée (200 / 401 / 400), l'accès protégé {@code GET /auth/profil}
 * avec/sans jeton, et l'<b>autorisation par rôle</b> (jeton valide mais rôle
 * insuffisant → 403).</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecuriteAuthentificationTest {

    private static final String EMAIL = "securite.test@iit.tn";
    private static final String MOT_DE_PASSE = "secret";

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UtilisateurRepository utilisateurRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void creerUtilisateur() {
        supprimerUtilisateur();
        utilisateurRepository.save(new Etudiant("Test", "Sécurité", EMAIL,
                passwordEncoder.encode(MOT_DE_PASSE), "GL", "3A"));
    }

    @AfterEach
    void supprimerUtilisateur() {
        utilisateurRepository.findByEmail(EMAIL).ifPresent(utilisateurRepository::delete);
    }

    @Test
    @DisplayName("Connexion valide : POST /auth/login -> 200 + jeton + rôle")
    void connexionReussie() throws Exception {
        mockMvc.perform(connexion(MOT_DE_PASSE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ETUDIANT"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    @DisplayName("Mauvais mot de passe : POST /auth/login -> 401 + message JSON")
    void connexionRefusee() throws Exception {
        mockMvc.perform(connexion("mauvais"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erreur").isNotEmpty());
    }

    @Test
    @DisplayName("Entrée invalide (email mal formé) : POST /auth/login -> 400")
    void connexionEntreeInvalide() throws Exception {
        String corps = objectMapper.writeValueAsString(Map.of("email", "pas-un-email", "motDePasse", MOT_DE_PASSE));

        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Accès protégé sans jeton : GET /auth/profil -> 401 + message JSON")
    void profilRefuseSansJeton() throws Exception {
        mockMvc.perform(get("/auth/profil"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erreur").value("Authentification requise"));
    }

    @Test
    @DisplayName("Jeton invalide : GET /auth/profil -> 401")
    void profilRefuseJetonInvalide() throws Exception {
        mockMvc.perform(get("/auth/profil").header(HttpHeaders.AUTHORIZATION, "Bearer pas-un-jeton"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Accès protégé avec jeton : GET /auth/profil -> 200 + identité")
    void profilAccepteAvecJeton() throws Exception {
        mockMvc.perform(get("/auth/profil").header(HttpHeaders.AUTHORIZATION, "Bearer " + jetonEtudiant()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.role").value("ETUDIANT"));
    }

    @Test
    @DisplayName("Autorisation par rôle : jeton ETUDIANT sur /admin/** -> 403 + message JSON")
    void accesRefuseParRole() throws Exception {
        // L'étudiant est bien authentifié, mais son rôle ne lui donne pas accès à /admin/**
        mockMvc.perform(get("/admin/quelque-chose").header(HttpHeaders.AUTHORIZATION, "Bearer " + jetonEtudiant()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erreur").value("Accès refusé"));
    }

    /** Se connecte avec le mot de passe valide et renvoie le jeton JWT. */
    private String jetonEtudiant() throws Exception {
        String corps = mockMvc.perform(connexion(MOT_DE_PASSE))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(corps).get("token").asText();
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder connexion(String motDePasse)
            throws Exception {
        String corps = objectMapper.writeValueAsString(Map.of("email", EMAIL, "motDePasse", motDePasse));
        return post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(corps);
    }
}
