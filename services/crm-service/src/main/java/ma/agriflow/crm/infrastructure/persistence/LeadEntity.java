package ma.agriflow.crm.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import ma.agriflow.crm.domain.Lead;

@Entity
@Table(name = "leads")
public class LeadEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 150)
    private String company;

    @Column(length = 254)
    private String email;

    @Column(length = 30)
    private String phone;

    @Column(length = 50)
    private String source;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Lead.Status status;

    @Column(name = "customer_id")
    private UUID customerId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected LeadEntity() {}

    static LeadEntity from(Lead l) {
        LeadEntity e = new LeadEntity();
        e.id = l.id();
        e.tenantId = l.tenantId();
        e.name = l.name();
        e.company = l.company();
        e.email = l.email();
        e.phone = l.phone();
        e.source = l.source();
        e.status = l.status();
        e.customerId = l.customerId();
        e.createdAt = l.createdAt();
        e.updatedAt = l.updatedAt();
        return e;
    }

    Lead toDomain() {
        return Lead.restore(
                id, tenantId, name, company, email, phone, source, status, customerId, createdAt, updatedAt);
    }
}
