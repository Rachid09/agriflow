package ma.agriflow.farm.application.tenancy;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Lecture des projections locales d'organisations et d'adhesions (ADR-0021). */
public interface TenantAccessPort {

    /** Statut connu du tenant ({@code ACTIVE} / {@code SUSPENDED}), vide si inconnu. */
    Optional<String> tenantStatus(UUID tenantId);

    /** Roles metier de l'adhesion active, vide si l'utilisateur n'est pas membre. */
    Optional<Set<String>> activeRoles(UUID tenantId, String userId);
}
