package ma.agriflow.organization.infrastructure.messaging;

import java.util.Map;

/**
 * Topics publies par organization-service (ADR-0019).
 *
 * <p>Source : {@code contracts/asyncapi/organization-events.yaml}.
 */
public final class OrganizationTopics {

    public static final String ORGANIZATION_CREATED = "agriflow.organization.organization-created";

    private static final Map<String, String> TOPIC_BY_EVENT_TYPE = Map.of("OrganizationCreated", ORGANIZATION_CREATED);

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
