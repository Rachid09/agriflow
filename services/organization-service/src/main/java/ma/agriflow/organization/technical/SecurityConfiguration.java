package ma.agriflow.organization.technical;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Securite du service : validation LOCALE des JWT emis par Keycloak.
 *
 * <p>Conformement a ADR-0004, la signature du jeton est verifiee localement via le JWKS de Keycloak.
 * Aucun appel HTTP n'est effectue vers Keycloak a chaque requete.
 *
 * <p>Le service est sans session ({@code STATELESS}) : chaque requete porte son propre jeton.
 *
 * <p>Cette protection existe ICI et non uniquement sur la gateway : un service accessible depuis le
 * reseau interne ne doit pas dependre d'un composant amont pour son controle d'acces. Si la gateway
 * etait contournee ou mal configuree, le service resterait protege.
 *
 * <p>Rappel ADR-0004 : le {@code tenantId} eventuellement present dans un jeton ne suffit jamais a
 * autoriser une operation. La verification de l'adhesion (Membership) sera implementee avec les
 * fonctionnalites correspondantes.
 */
@Configuration
public class SecurityConfiguration {

    /**
     * Role technique Keycloak requis pour administrer les organisations (RG-ORG-06).
     *
     * <p>Sans le prefixe {@code ROLE_}, que {@code hasRole} ajoute automatiquement.
     */
    public static final String PLATFORM_ADMIN_ROLE = "agriflow-platform-admin";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        // Endpoints techniques de sonde, requis par Docker et les orchestrateurs.
                        .requestMatchers(HttpMethod.GET, "/actuator/health/**", "/actuator/info")
                        .permitAll()
                        // Documentation OpenAPI, exposee uniquement hors production (voir application.yml).
                        .requestMatchers(HttpMethod.GET, "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                        .permitAll()
                        // Les trois operations sur les organisations sont reservees a
                        // l'administrateur plateforme dans cette iteration. L'acces d'un
                        // utilisateur aux organisations dont il est membre sera traite
                        // avec Membership.
                        // Adhesions et invitations : controle metier par adhesion, dans les
                        // cas d'utilisation (ADR-0004, ADR-0021).
                        .requestMatchers(
                                "/api/v1/organizations/*/invitations/**", "/api/v1/organizations/*/memberships/**")
                        .authenticated()
                        .requestMatchers("/api/v1/memberships/**", "/api/v1/invitations/**")
                        .authenticated()
                        // Creation, consultation, suspension, reactivation : PLATFORM_ADMIN (RG-ORG-06).
                        .requestMatchers("/api/v1/organizations/**")
                        .hasRole(PLATFORM_ADMIN_ROLE)
                        .anyRequest()
                        .authenticated())
                .oauth2ResourceServer(
                        oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(new KeycloakRealmRoleConverter())))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Desactive car l'API est sans etat et authentifiee par jeton Bearer, non par cookie.
                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
