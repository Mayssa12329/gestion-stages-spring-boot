package tn.iit.stages.securite;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tn.iit.stages.entites.Utilisateur;

/**
 * Génère et valide les jetons JWT (mode « stateless »).
 *
 * <p>Le jeton contient l'email de l'utilisateur (sujet) et son rôle, et est
 * signé en HMAC-SHA avec une clé secrète. Aucune session côté serveur n'est
 * créée : ce fonctionnement convient à un front CSR (Angular / React).</p>
 */
@Component
public class JwtService {

    private final SecretKey cle;
    private final long dureeValiditeMs;

    public JwtService(
            @Value("${securite.jwt.secret:dev-secret-a-changer-0123456789abcdef0123456789abcdef}") String secret,
            @Value("${securite.jwt.expiration-ms:3600000}") long dureeValiditeMs) {
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.dureeValiditeMs = dureeValiditeMs;
    }

    /** Produit un jeton signé pour l'utilisateur authentifié. */
    public String genererToken(Utilisateur utilisateur) {
        Date maintenant = new Date();
        return Jwts.builder()
                .subject(utilisateur.getEmail())
                .claim("role", utilisateur.getRole())
                .issuedAt(maintenant)
                .expiration(new Date(maintenant.getTime() + dureeValiditeMs))
                .signWith(cle)
                .compact();
    }

    /** Vérifie la signature et renvoie les données du jeton (lève une exception s'il est invalide ou expiré). */
    public Claims verifierEtLire(String token) {
        return Jwts.parser().verifyWith(cle).build().parseSignedClaims(token).getPayload();
    }
}
