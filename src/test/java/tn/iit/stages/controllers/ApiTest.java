package tn.iit.stages.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Nécessite PostgreSQL : docker compose up -d db */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ApiTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;

    @Test
    void cycleCompletDUnStage() throws Exception {
        long offre = premierId("/api/offres");
        long prof = premierId("/api/enseignants");
        long candidature = premierId("/api/candidatures");

        long stage = idCree(patch("/api/candidatures/" + candidature + "/validation"), 200);
        mvc.perform(patch("/api/candidatures/" + candidature + "/validation")).andExpect(status().isConflict());
        mvc.perform(delete("/api/offres/" + offre)).andExpect(status().isConflict());

        mvc.perform(corps(put("/api/stages/" + stage + "/encadrant"), "{\"enseignantId\":" + prof + "}"))
                .andExpect(jsonPath("$.statut").value("EN_COURS"));

        long reunion = idCree(corps(post("/api/stages/" + stage + "/reunions"),
                "{\"date\":\"2099-01-10T10:00:00\",\"lieu\":\"B2\"}"), 201);
        long observation = idCree(corps(post("/api/stages/" + stage + "/observations"),
                "{\"texte\":\"Bien\",\"reunionId\":" + reunion + "}"), 201);
        mvc.perform(corps(post("/api/observations/" + observation + "/recommandations"),
                "{\"texte\":\"Ajouter des tests\"}")).andExpect(status().isCreated());
        // une réunion liée à une observation ne peut pas être annulée
        mvc.perform(delete("/api/reunions/" + reunion)).andExpect(status().isConflict());

        long avancement = idCree(corps(post("/api/stages/" + stage + "/avancements"),
                "{\"description\":\"Début\",\"pourcentage\":10}"), 201);
        mvc.perform(corps(put("/api/avancements/" + avancement), "{\"description\":\"Suite\",\"pourcentage\":20}"))
                .andExpect(jsonPath("$.pourcentage").value(20));
        mvc.perform(delete("/api/avancements/" + avancement)).andExpect(status().isNoContent());

        mvc.perform(delete("/api/stages/" + stage)).andExpect(status().isNoContent());
        mvc.perform(get("/api/stages/" + stage)).andExpect(status().isNotFound());
    }

    @Test
    void refuseDesDonneesInvalidesEtUnMauvaisMotDePasse() throws Exception {
        mvc.perform(corps(post("/api/etudiants"), "{\"nom\":\"\",\"email\":\"faux\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.email").exists());
        mvc.perform(corps(post("/api/auth/login"), "{\"email\":\"sara@iit.tn\",\"motDePasse\":\"non\"}"))
                .andExpect(status().isUnauthorized());
    }

    private MockHttpServletRequestBuilder corps(MockHttpServletRequestBuilder requete, String contenu) {
        return requete.contentType(MediaType.APPLICATION_JSON).content(contenu);
    }

    private long idCree(MockHttpServletRequestBuilder requete, int statut) throws Exception {
        String reponse = mvc.perform(requete).andExpect(status().is(statut))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(reponse).get("id").asLong();
    }

    private long premierId(String url) throws Exception {
        String reponse = mvc.perform(get(url)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(reponse).get(0).get("id").asLong();
    }
}
