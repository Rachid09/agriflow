package ma.agriflow.farm.infrastructure.projection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Projection locale du statut d'une organisation (ADR-0021). */
@Entity
@Table(name = "tenants")
public class TenantEntity {

    @Id
    @Column(name = "tenant_id")
    private UUID tenantId;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "last_event_at", nullable = false)
    private Instant lastEventAt;

    protected TenantEntity() {}

    public TenantEntity(UUID tenantId, String status, Instant lastEventAt) {
        this.tenantId = tenantId;
        this.status = status;
        this.lastEventAt = lastEventAt;
    }

    /** Applique l'evenement s'il est plus recent que le dernier applique. */
    public boolean apply(String newStatus, Instant occurredAt) {
        if (!occurredAt.isAfter(lastEventAt)) {
            return false;
        }
        this.status = newStatus;
        this.lastEventAt = occurredAt;
        return true;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getStatus() {
        return status;
    }
}
