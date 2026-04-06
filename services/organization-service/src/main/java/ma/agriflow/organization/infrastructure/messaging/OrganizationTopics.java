package ma.agriflow.organization.infrastructure.messaging;

import java.util.Map;

/**
 * Topics publies par organization-service (ADR-0019).
 *
 * <p>Source : {@code contracts/asyncapi/organization-events.yaml}.
 */
public final class OrganizationTopics {

    public static final String ORGANIZATION_CREATED = "agriflow.organization.organization-created";
    public static final String ORGANIZATION_SUSPENDED = "agriflow.organization.organization-suspended";
    public static final String ORGANIZATION_REACTIVATED = "agriflow.organization.organization-reactivated";
    public static final String MEMBERSHIP_CREATED = "agriflow.organization.membership-created";
    public static final String MEMBERSHIP_ROLES_CHANGED = "agriflow.organization.membership-roles-changed";
    public static final String MEMBERSHIP_REVOKED = "agriflow.organization.membership-revoked";

    private static final Map<String, String> TOPIC_BY_EVENT_TYPE = Map.of(
            "OrganizationCreated", ORGANIZATION_CREATED,
            "OrganizationSuspended", ORGANIZATION_SUSPENDED,
            "OrganizationReactivated", ORGANIZATION_REACTIVATED,
            "MembershipCreated", MEMBERSHIP_CREATED,
            "MembershipRolesChanged", MEMBERSHIP_ROLES_CHANGED,
            "MembershipRevoked", MEMBERSHIP_REVOKED);

    /** Tous les topics publies, pour leur declaration au demarrage. */
    public static java.util.Collection<String> all() {
        return TOPIC_BY_EVENT_TYPE.values();
    }

    private OrganizationTopics() {}

    /** @throws IllegalArgumentException si le type n'a pas de topic declare : pas de topic implicite. */
    public static String forEventType(String eventType) {
        String topic = TOPIC_BY_EVENT_TYPE.get(eventType);
        if (topic == null) {
            throw new IllegalArgumentException("Aucun topic declare pour l'evenement " + eventType);
        }
        return topic;
    }
}
