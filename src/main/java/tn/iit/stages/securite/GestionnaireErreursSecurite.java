package tn.iit.stages.securite;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/**
 * Renvoie les erreurs de sécurité au format JSON {@code {"erreur":"..."}}, cohérent
 * avec le reste de l'API (voir {@link tn.iit.stages.controleurs.GestionnaireExceptions}).
 *
 * <ul>
 *   <li>requête <b>non authentifiée</b> (jeton absent ou invalide) → {@code 401} ;</li>
 *   <li>utilisateur authentifié mais au <b>rôle insuffisant</b> → {@code 403}.</li>
 * </ul>
 *
 * <p>Sans cette classe, Spring Security renverrait un corps vide et un {@code 403}
 * dans les deux cas.</p>
 */
@Component
public class GestionnaireErreursSecurite implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override
    public void commence(HttpServletRequest requete, HttpServletResponse reponse,
                         AuthenticationException exception) throws IOException {
        ecrire(reponse, HttpStatus.UNAUTHORIZED, "Authentification requise");
    }

    @Override
    public void handle(HttpServletRequest requete, HttpServletResponse reponse,
                       AccessDeniedException exception) throws IOException {
        ecrire(reponse, HttpStatus.FORBIDDEN, "Accès refusé");
    }

    /** Écrit une réponse JSON minimale (les messages sont des constantes, aucune injection possible). */
    private void ecrire(HttpServletResponse reponse, HttpStatus statut, String message) throws IOException {
        reponse.setStatus(statut.value());
        reponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
        reponse.setCharacterEncoding(StandardCharsets.UTF_8.name());
        reponse.getWriter().write("{\"erreur\":\"" + message + "\"}");
    }
}
