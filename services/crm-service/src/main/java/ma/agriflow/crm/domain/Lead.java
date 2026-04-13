package ma.agriflow.crm.domain;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Prospect commercial. */
public final class Lead {

    public enum Status {
        NEW,
        QUALIFIED,
        CONVERTED,
        LOST
    }

    private final UUID id;
    private final UUID tenantId;
    private final String name;
    private final String company;
    private final String email;
    private final String phone;
    private final String source;
    private Status status;
    private UUID customerId;
    private final Instant createdAt;
    private Instant updatedAt;

    private Lead(
            UUID id,
            UUID tenantId,
            String name,
            String company,
            String email,
            String phone,
            String source,
            Status status,
            UUID customerId,
            Instant createdAt,
            Instant updatedAt) {
        this.id = Objects.requireNonNull(id);
        this.tenantId = Objects.requireNonNull(tenantId);
        this.name = Contact.requiredText(name, "Le nom du prospect", 150);
        this.company = Contact.optionalText(company, "La societe", 150);
        this.email = Contact.email(email);
        this.phone = Contact.phone(phone);
        if (this.email == null && this.phone == null) {
            throw new CrmRuleViolationException("Un prospect doit avoir un e-mail ou un telephone.");
        }
        this.source = Contact.optionalText(source, "La source", 50);
        this.status = Objects.requireNonNull(status);
        this.customerId = customerId;
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public static Lead create(
            UUID tenantId, String name, String company, String email, String phone, String source, Clock clock) {
        Instant now = Instant.now(clock);
        return new Lead(UUID.randomUUID(), tenantId, name, company, email, phone, source, Status.NEW, null, now, now);
    }

    public static Lead restore(
            UUID id,
            UUID tenantId,
            String name,
            String company,
            String email,
            String phone,
            String source,
            Status status,
            UUID customerId,
            Instant createdAt,
            Instant updatedAt) {
        return new Lead(id, tenantId, name, company, email, phone, source, status, customerId, createdAt, updatedAt);
    }

    public void qualify(Clock clock) {
        requireOpen();
        status = Status.QUALIFIED;
        updatedAt = Instant.now(clock);
    }

    public void markLost(Clock clock) {
        requireOpen();
        status = Status.LOST;
        updatedAt = Instant.now(clock);
    }

    /** RG-CRM-01 : une seule conversion. Le client herite du nom et des coordonnees du prospect. */
    public Customer convert(String city, Clock clock) {
        requireOpen();
        Instant now = Instant.now(clock);
        Customer customer = new Customer(UUID.randomUUID(), tenantId, displayName(), email, phone, city, id, now);
        status = Status.CONVERTED;
        customerId = customer.id();
        updatedAt = now;
        return customer;
    }

    private String displayName() {
        return company != null ? company : name;
    }

    private void requireOpen() {
        if (status == Status.CONVERTED) {
            throw new CrmRuleViolationException("Ce prospect est deja converti.");
        }
        if (status == Status.LOST) {
            throw new CrmRuleViolationException("Ce prospect est marque perdu.");
        }
    }

    public UUID id() {
        return id;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public String name() {
        return name;
    }

    public String company() {
        return company;
    }

    public String email() {
        return email;
    }

    public String phone() {
        return phone;
    }

    public String source() {
        return source;
    }

    public Status status() {
        return status;
    }

    public UUID customerId() {
        return customerId;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
