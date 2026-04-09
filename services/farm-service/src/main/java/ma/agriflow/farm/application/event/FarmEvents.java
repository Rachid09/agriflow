package ma.agriflow.farm.application.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Payloads publies par farm-service (schemaVersion 1). Contrat : contracts/asyncapi/farm-events.yaml. */
public final class FarmEvents {

    public static final int V1 = 1;
    public static final String PLOT_CREATED = "PlotCreated";
    public static final String CROP_CYCLE_STARTED = "CropCycleStarted";
    public static final String HARVEST_RECORDED = "HarvestRecorded";

    private FarmEvents() {}

    public record PlotCreated(UUID plotId, String name, BigDecimal areaHectares) {}

    public record CropCycleStarted(UUID cropCycleId, UUID plotId, String crop, LocalDate startDate) {}

    public record HarvestRecorded(
            UUID harvestId,
            UUID cropCycleId,
            UUID plotId,
            String crop,
            LocalDate harvestDate,
            BigDecimal quantityKg,
            BigDecimal availableKg) {}
}
