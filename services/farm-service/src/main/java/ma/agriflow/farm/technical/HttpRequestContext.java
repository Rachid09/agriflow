package ma.agriflow.farm.technical;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import java.util.UUID;
import ma.agriflow.farm.application.tenancy.RequestContext;
import ma.agriflow.farm.application.tenancy.TenantExceptions;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Utilisateur (JWT) et tenant demande (en-tete) de la requete HTTP courante. */
@Component
public class HttpRequestContext implements RequestContext {

    public static final String TENANT_HEADER = "X-Tenant-Id";

    @Override
    public String userId() {
        if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken token) {
            return token.getToken().getSubject();
        }
        throw new AuthenticationCredentialsNotFoundException("Aucun utilisateur authentifie.");
    }

    @Override
    public Optional<UUID> requestedTenant() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return Optional.empty();
        }
        HttpServletRequest request = attributes.getRequest();
        String header = request.getHeader(TENANT_HEADER);
        if (header == null || header.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(header.strip()));
        } catch (IllegalArgumentException exception) {
            throw new TenantExceptions.TenantNotSelected();
        }
    }
}
