package ma.agriflow.crm.domain;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Client d'une organisation (RG-CRM-02). {@code leadId} renseigne si issu d'une conversion. */
public record Customer(
        UUID id, UUID tenantId, String name, String email, String phone, String city, UUID leadId, Instant createdAt) {

    public Customer {
        Objects.requireNonNull(id);
        Objects.requireNonNull(tenantId);
        Objects.requireNonNull(createdAt);
        name = Contact.requiredText(name, "Le nom du client", 150);
        email = Contact.email(email);
        phone = Contact.phone(phone);
        city = Contact.optionalText(city, "La ville", 100);
    }

    /** Creation directe (Q12 : autorisee, voir domaine.md). */
    public static Customer create(UUID tenantId, String name, String email, String phone, String city, Clock clock) {
        return new Customer(UUID.randomUUID(), tenantId, name, email, phone, city, null, Instant.now(clock));
    }
}
