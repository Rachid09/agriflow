package ma.agriflow.farm.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import ma.agriflow.farm.domain.CropCycle;

@Entity
@Table(name = "crop_cycles")
public class CropCycleEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(name = "plot_id", nullable = false, updatable = false)
    private UUID plotId;

    @Column(nullable = false, length = 80)
    private String crop;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "expected_end_date")
    private LocalDate expectedEndDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CropCycle.Status status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected CropCycleEntity() {}

    static CropCycleEntity from(CropCycle c) {
        CropCycleEntity e = new CropCycleEntity();
        e.id = c.id();
        e.tenantId = c.tenantId();
        e.plotId = c.plotId();
        e.crop = c.crop();
        e.startDate = c.startDate();
        e.expectedEndDate = c.expectedEndDate();
        e.endDate = c.endDate();
        e.status = c.status();
        e.createdAt = c.createdAt();
        return e;
    }

    CropCycle toDomain() {
        return CropCycle.restore(id, tenantId, plotId, crop, startDate, expectedEndDate, endDate, status, createdAt);
    }
}
