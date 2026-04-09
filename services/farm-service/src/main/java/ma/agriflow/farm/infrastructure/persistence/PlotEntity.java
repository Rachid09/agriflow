package ma.agriflow.farm.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import ma.agriflow.farm.domain.Plot;

@Entity
@Table(name = "plots")
public class PlotEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "area_hectares", nullable = false, precision = 12, scale = 4)
    private BigDecimal areaHectares;

    @Column(length = 200)
    private String location;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected PlotEntity() {}

    static PlotEntity from(Plot p) {
        PlotEntity e = new PlotEntity();
        e.id = p.id();
        e.tenantId = p.tenantId();
        e.name = p.name();
        e.areaHectares = p.areaHectares();
        e.location = p.location();
        e.createdAt = p.createdAt();
        return e;
    }

    Plot toDomain() {
        return new Plot(id, tenantId, name, areaHectares.stripTrailingZeros(), location, createdAt);
    }
}
