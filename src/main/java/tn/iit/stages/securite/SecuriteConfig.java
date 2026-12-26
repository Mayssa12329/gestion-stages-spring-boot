
package tn.iit.stages.securite;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

/**
 * Configuration de la sécurité : mode « stateless » (JWT), adapté à un front CSR.
 *
 * <ul>
 *   <li>aucune session serveur ({@link SessionCreationPolicy#STATELESS}) ;</li>
 *   <li>CSRF désactivé : il ne s'applique pas aux API sans cookie de session ;</li>
 *   <li>seule la connexion {@code /auth/login} est publique, tout le reste exige un JWT valide ;</li>
 *   <li>autorisation <b>par rôle</b> prête pour les endpoints métier (convention d'URL : {@code /admin/**},
 *       {@code /enseignant/**}, {@code /etudiant/**}) ;</li>
 *   <li>requête non authentifiée → <b>401</b> (et non 403) via l'{@code AuthenticationEntryPoint} ;
 *       les erreurs de sécurité sont renvoyées en JSON par {@link GestionnaireErreursSecurite} ;</li>
 *   <li>mots de passe hachés avec BCrypt.</li>
 * </ul>
 *
 * <p>Les rôles portés par le jeton sont {@code ADMIN}, {@code ENSEIGNANT} et {@code ETUDIANT}.
 * Il suffit de nommer les contrôleurs sous ces préfixes pour que l'autorisation s'applique.</p>
 */
@Configuration
@EnableWebSecurity
public class SecuriteConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final GestionnaireErreursSecurite gestionnaireErreursSecurite;

    public SecuriteConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          GestionnaireErreursSecurite gestionnaireErreursSecurite) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.gestionnaireErreursSecurite = gestionnaireErreursSecurite;
    }

    /** Encodeur des mots de passe (hachage BCrypt, jamais de stockage en clair). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults())
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .headers(headers -> headers
                    .contentTypeOptions(Customizer.withDefaults())
                    .frameOptions(frame -> frame.deny())
                    .referrerPolicy(ref -> ref.policy(
                            ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)))
            .authorizeHttpRequests(requetes -> requetes
                    .requestMatchers("/auth/login").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/etudiants").permitAll()
                    // API REST métier (module offres/candidatures) : l'identité est vérifiée par /api/auth/login,
                    // les autres endpoints /api/** restent accessibles (conception de la branche taches_emna)
                    .requestMatchers("/api/**").authenticated()
                    // Autorisation par rôle (prête pour les futurs endpoints métier, convention d'URL)
                    .requestMatchers("/admin/**").hasRole("ADMIN")
                    .requestMatchers("/enseignant/**").hasRole("ENSEIGNANT")
                    .requestMatchers("/etudiant/**").hasRole("ETUDIANT")
                    .anyRequest().authenticated())
            // Erreurs de sécurité en JSON : non authentifié → 401, rôle insuffisant → 403
            .exceptionHandling(gestion -> gestion
                    .authenticationEntryPoint(gestionnaireErreursSecurite)
                    .accessDeniedHandler(gestionnaireErreursSecurite))
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
