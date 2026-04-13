package ma.agriflow.crm.infrastructure.messaging;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Topics produits et consommes par crm-service (ADR-0019, ADR-0022). */
public final class CrmTopics {

    public static final String LEAD_CONVERTED = "agriflow.crm.lead-converted";
    public static final String CUSTOMER_CREATED = "agriflow.crm.customer-created";

    private static final Map<String, String> TOPIC_BY_EVENT_TYPE =
            Map.of("LeadConverted", LEAD_CONVERTED, "CustomerCreated", CUSTOMER_CREATED);

    /** Topics d'organization-service consommes pour les projections (ADR-0021). */
    public static final List<String> CONSUMED = List.of(
            "agriflow.organization.organization-created",
            "agriflow.organization.organization-suspended",
            "agriflow.organization.organization-reactivated",
            "agriflow.organization.membership-created",
            "agriflow.organization.membership-roles-changed",
            "agriflow.organization.membership-revoked");

    public static final String DLT_SUFFIX = ".dlt";

    private CrmTopics() {}

    public static Collection<String> produced() {
        return TOPIC_BY_EVENT_TYPE.values();
    }

    public static String forEventType(String eventType) {
        String topic = TOPIC_BY_EVENT_TYPE.get(eventType);
        if (topic == null) {
            throw new IllegalArgumentException("Aucun topic declare pour l'evenement " + eventType);
        }
        return topic;
    }
}
