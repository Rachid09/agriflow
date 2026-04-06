package ma.agriflow.organization.technical;

import ma.agriflow.organization.application.security.CurrentUser;
import ma.agriflow.organization.application.security.CurrentUserProvider;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/** Utilisateur courant extrait du JWT Keycloak valide par Spring Security. */
@Component
public class JwtCurrentUserProvider implements CurrentUserProvider {

    private static final String PLATFORM_ADMIN_AUTHORITY = "ROLE_" + SecurityConfiguration.PLATFORM_ADMIN_ROLE;

    @Override
    public CurrentUser current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken token)) {
            throw new AuthenticationCredentialsNotFoundException("Aucun utilisateur authentifie.");
        }
        boolean platformAdmin = token.getAuthorities().stream()
                .anyMatch(authority -> PLATFORM_ADMIN_AUTHORITY.equals(authority.getAuthority()));
        return new CurrentUser(
                token.getToken().getSubject(), token.getToken().getClaimAsString("email"), platformAdmin);
    }
}
