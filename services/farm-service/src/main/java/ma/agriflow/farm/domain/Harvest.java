package ma.agriflow.farm.domain;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Recolte enregistree sur un cycle de culture.
 *
 * <p>{@code reservedKg} est modifie uniquement par la reservation (RG-FARM-04) ; {@code version} sert
 * au verrou optimiste.
 */
public final class Harvest {

    private final UUID id;
    private final UUID tenantId;
    private final UUID cropCycleId;
    private final UUID plotId;
    private final String crop;
    private final LocalDate harvestDate;
    private final BigDecimal quantityKg;
    private BigDecimal reservedKg;
    private final long version;
    private final Instant createdAt;

    private Harvest(
            UUID id,
            UUID tenantId,
            UUID cropCycleId,
            UUID plotId,
            String crop,
            LocalDate harvestDate,
            BigDecimal quantityKg,
            BigDecimal reservedKg,
            long version,
            Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.tenantId = Objects.requireNonNull(tenantId);
        this.cropCycleId = Objects.requireNonNull(cropCycleId);
        this.plotId = Objects.requireNonNull(plotId);
        this.crop = Objects.requireNonNull(crop);
        this.harvestDate = Objects.requireNonNull(harvestDate);
        if (quantityKg == null || quantityKg.signum() <= 0) {
            throw new FarmRuleViolationException("La quantite recoltee doit etre strictement positive.");
        }
        if (quantityKg.scale() > 3) {
            throw new FarmRuleViolationException("La quantite accepte au plus 3 decimales.");
        }
        this.quantityKg = quantityKg;
        this.reservedKg = Objects.requireNonNull(reservedKg);
        this.version = version;
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    /** RG-FARM-02, RG-FARM-03 : la recolte herite du tenant, de la parcelle et de la culture du cycle. */
    public static Harvest record(CropCycle cycle, LocalDate harvestDate, BigDecimal quantityKg, Clock clock) {
        cycle.requireHarvestDate(harvestDate);
        return new Harvest(
                UUID.randomUUID(),
                cycle.tenantId(),
                cycle.id(),
                cycle.plotId(),
                cycle.crop(),
                harvestDate,
                quantityKg,
                BigDecimal.ZERO,
                0,
                Instant.now(clock));
    }

    public static Harvest restore(
            UUID id,
            UUID tenantId,
            UUID cropCycleId,
            UUID plotId,
            String crop,
            LocalDate harvestDate,
            BigDecimal quantityKg,
            BigDecimal reservedKg,
            long version,
            Instant createdAt) {
        return new Harvest(
                id, tenantId, cropCycleId, plotId, crop, harvestDate, quantityKg, reservedKg, version, createdAt);
    }

    public BigDecimal availableKg() {
        return quantityKg.subtract(reservedKg);
    }

    public UUID id() {
        return id;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public UUID cropCycleId() {
        return cropCycleId;
    }

    public UUID plotId() {
        return plotId;
    }

    public String crop() {
        return crop;
    }

    public LocalDate harvestDate() {
        return harvestDate;
    }

    public BigDecimal quantityKg() {
        return quantityKg;
    }

    public BigDecimal reservedKg() {
        return reservedKg;
    }

    public long version() {
        return version;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
