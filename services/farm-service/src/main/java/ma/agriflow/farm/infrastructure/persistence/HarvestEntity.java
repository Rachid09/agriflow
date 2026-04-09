package ma.agriflow.farm.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import ma.agriflow.farm.domain.Harvest;

@Entity
@Table(name = "harvests")
public class HarvestEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(name = "crop_cycle_id", nullable = false, updatable = false)
    private UUID cropCycleId;

    @Column(name = "plot_id", nullable = false, updatable = false)
    private UUID plotId;

    @Column(nullable = false, updatable = false, length = 80)
    private String crop;

    @Column(name = "harvest_date", nullable = false, updatable = false)
    private LocalDate harvestDate;

    @Column(name = "quantity_kg", nullable = false, updatable = false, precision = 14, scale = 3)
    private BigDecimal quantityKg;

    @Column(name = "reserved_kg", nullable = false, precision = 14, scale = 3)
    private BigDecimal reservedKg;

    @Version
    private long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HarvestEntity() {}

    static HarvestEntity from(Harvest h) {
        HarvestEntity e = new HarvestEntity();
        e.id = h.id();
        e.tenantId = h.tenantId();
        e.cropCycleId = h.cropCycleId();
        e.plotId = h.plotId();
        e.crop = h.crop();
        e.harvestDate = h.harvestDate();
        e.quantityKg = h.quantityKg();
        e.reservedKg = h.reservedKg();
        e.version = h.version();
        e.createdAt = h.createdAt();
        return e;
    }

    Harvest toDomain() {
        return Harvest.restore(
                id,
                tenantId,
                cropCycleId,
                plotId,
                crop,
                harvestDate,
                quantityKg.stripTrailingZeros(),
                reservedKg.stripTrailingZeros(),
                version,
                createdAt);
    }
}
