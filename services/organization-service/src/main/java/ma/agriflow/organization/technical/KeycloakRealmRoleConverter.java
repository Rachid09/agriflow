package ma.agriflow.organization.technical;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/**
 * Extraction des roles de realm Keycloak depuis un JWT.
 *
 * <p>Spring Security lit par defaut la revendication {@code scope}, alors que Keycloak place ses
 * roles de realm dans {@code realm_access.roles}. Sans ce convertisseur, aucun role n'est reconnu et
 * toute verification d'autorisation echoue.
 *
 * <p>Les roles sont prefixes par {@code ROLE_}, convention attendue par {@code hasRole(...)}.
 *
 * <p>Seuls les roles de REALM sont lus. Les roles client ({@code resource_access}) ne sont pas
 * utilises : les roles techniques d'AgriFlow sont definis au niveau du realm (voir ADR-0004).
 *
 * <p>Rappel : ces roles sont des roles TECHNIQUES. Les droits metier dependant d'une organisation
 * releveront de Membership, et non du jeton.
 */
public class KeycloakRealmRoleConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final String REALM_ACCESS_CLAIM = "realm_access";
    private static final String ROLES_FIELD = "roles";
    private static final String ROLE_PREFIX = "ROLE_";

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        return new JwtAuthenticationToken(jwt, extractAuthorities(jwt));
    }

    @SuppressWarnings("unchecked")
    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaim(REALM_ACCESS_CLAIM);
        if (realmAccess == null) {
            return List.of();
        }

        Object roles = realmAccess.get(ROLES_FIELD);
        if (!(roles instanceof Collection<?> roleCollection)) {
            return List.of();
        }

        return roleCollection.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority(ROLE_PREFIX + role))
                .toList();
    }
}
