package ma.agriflow.organization.application.event;

import java.util.Set;
import java.util.UUID;
import ma.agriflow.organization.domain.membership.MembershipRole;

/**
 * Payloads publies par organization-service (Published Language, schemaVersion 1).
 *
 * <p>Contrat : {@code contracts/asyncapi/organization-events.yaml}.
 */
public final class EventTypes {

    public static final int V1 = 1;

    public static final String ORGANIZATION_SUSPENDED = "OrganizationSuspended";
    public static final String ORGANIZATION_REACTIVATED = "OrganizationReactivated";
    public static final String MEMBERSHIP_CREATED = "MembershipCreated";
    public static final String MEMBERSHIP_ROLES_CHANGED = "MembershipRolesChanged";
    public static final String MEMBERSHIP_REVOKED = "MembershipRevoked";

    private EventTypes() {}

    public record OrganizationStatusChangedPayload(UUID organizationId, String status) {}

    public record MembershipPayload(UUID membershipId, UUID organizationId, String userId, Set<MembershipRole> roles) {}

    public record MembershipRevokedPayload(UUID membershipId, UUID organizationId, String userId) {}
}
