package ma.agriflow.farm.infrastructure.messaging;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Topics produits et consommes par farm-service (ADR-0019, ADR-0022). */
public final class FarmTopics {

    public static final String PLOT_CREATED = "agriflow.farm.plot-created";
    public static final String CROP_CYCLE_STARTED = "agriflow.farm.crop-cycle-started";
    public static final String HARVEST_RECORDED = "agriflow.farm.harvest-recorded";

    private static final Map<String, String> TOPIC_BY_EVENT_TYPE = Map.of(
            "PlotCreated", PLOT_CREATED,
            "CropCycleStarted", CROP_CYCLE_STARTED,
            "HarvestRecorded", HARVEST_RECORDED);

    /** Topics d'organization-service consommes pour les projections (ADR-0021). */
    public static final List<String> CONSUMED = List.of(
            "agriflow.organization.organization-created",
            "agriflow.organization.organization-suspended",
            "agriflow.organization.organization-reactivated",
            "agriflow.organization.membership-created",
            "agriflow.organization.membership-roles-changed",
            "agriflow.organization.membership-revoked");

    public static final String DLT_SUFFIX = ".dlt";

    private FarmTopics() {}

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
