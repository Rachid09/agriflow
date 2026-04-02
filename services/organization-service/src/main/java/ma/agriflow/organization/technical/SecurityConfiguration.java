package ma.agriflow.organization.technical;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Securite du service : validation LOCALE des JWT emis par Keycloak.
 *
 * <p>Conformement a ADR-0004, la signature du jeton est verifiee localement via le JWKS de Keycloak.
 * Aucun appel HTTP n'est effectue vers Keycloak ni vers organization-service a chaque requete.
 *
 * <p>Le service est sans session ({@code STATELESS}) : chaque requete porte son propre jeton.
 *
 * <p>Rappel ADR-0004 : le {@code tenant_id} eventuellement present dans un jeton ne suffit jamais a
 * autoriser une operation. La verification de l'adhesion (Membership) sera implementee avec les
 * fonctionnalites metier ; elle ne fait pas partie du bootstrap.
 */
@Configuration
public class SecurityConfiguration {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        // Endpoints techniques de sonde, requis par Docker et les orchestrateurs.
                        .requestMatchers(HttpMethod.GET, "/actuator/health/**", "/actuator/info")
                        .permitAll()
                        // Documentation OpenAPI, exposee uniquement hors production (voir application.yml).
                        .requestMatchers(HttpMethod.GET, "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Desactive car l'API est sans etat et authentifiee par jeton Bearer, non par cookie.
                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
