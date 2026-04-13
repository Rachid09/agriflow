package ma.agriflow.crm.application.tenancy;

import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Resout le tenant courant et verifie le droit d'y acceder (ADR-0001, ADR-0004, ADR-0022).
 *
 * <p>L'en-tete {@code X-Tenant-Id} indique l'organisation choisie ; l'acces n'est accorde que si la
 * projection locale contient une adhesion active de l'utilisateur dans cette organisation.
 */
@Component
public class TenantGuard {

    /** Roles autorises a modifier les donnees commerciales. */
    public static final Set<String> CRM_WRITERS = Set.of("ORG_ADMIN", "SALES_MANAGER");

    private final RequestContext requestContext;
    private final TenantAccessPort access;

    public TenantGuard(RequestContext requestContext, TenantAccessPort access) {
        this.requestContext = requestContext;
        this.access = access;
    }

    /** Lecture : toute adhesion active, y compris dans une organisation suspendue. */
    public UUID forRead() {
        UUID tenantId = requestContext.requestedTenant().orElseThrow(TenantExceptions.TenantNotSelected::new);
        roles(tenantId);
        return tenantId;
    }

    /** Ecriture : role autorise ET organisation active (RG-CRM-03). */
    public UUID forWrite(Set<String> allowedRoles) {
        UUID tenantId = requestContext.requestedTenant().orElseThrow(TenantExceptions.TenantNotSelected::new);
        Set<String> roles = roles(tenantId);
        if (roles.stream().noneMatch(allowedRoles::contains)) {
            throw new TenantExceptions.TenantAccessDenied(tenantId);
        }
        if (!"ACTIVE".equals(access.tenantStatus(tenantId).orElse(null))) {
            throw new TenantExceptions.TenantSuspended(tenantId);
        }
        return tenantId;
    }

    private Set<String> roles(UUID tenantId) {
        return access.activeRoles(tenantId, requestContext.userId())
                .orElseThrow(() -> new TenantExceptions.TenantAccessDenied(tenantId));
    }
}
