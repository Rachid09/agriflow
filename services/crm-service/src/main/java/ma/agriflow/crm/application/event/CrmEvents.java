package ma.agriflow.crm.application.event;

import java.util.UUID;

/** Payloads publies par crm-service (schemaVersion 1). Contrat : contracts/asyncapi/crm-events.yaml. */
public final class CrmEvents {

    public static final int V1 = 1;
    public static final String LEAD_CONVERTED = "LeadConverted";
    public static final String CUSTOMER_CREATED = "CustomerCreated";

    private CrmEvents() {}

    public record LeadConverted(UUID leadId, UUID customerId, String leadName) {}

    public record CustomerCreated(UUID customerId, String name, String email, String phone, String city, UUID leadId) {}
}
