package ma.agriflow.crm.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import ma.agriflow.crm.domain.Customer;

@Entity
@Table(name = "customers")
public class CustomerEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 254)
    private String email;

    @Column(length = 30)
    private String phone;

    @Column(length = 100)
    private String city;

    @Column(name = "lead_id", updatable = false)
    private UUID leadId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected CustomerEntity() {}

    static CustomerEntity from(Customer c) {
        CustomerEntity e = new CustomerEntity();
        e.id = c.id();
        e.tenantId = c.tenantId();
        e.name = c.name();
        e.email = c.email();
        e.phone = c.phone();
        e.city = c.city();
        e.leadId = c.leadId();
        e.createdAt = c.createdAt();
        return e;
    }

    Customer toDomain() {
        return new Customer(id, tenantId, name, email, phone, city, leadId, createdAt);
    }
}
