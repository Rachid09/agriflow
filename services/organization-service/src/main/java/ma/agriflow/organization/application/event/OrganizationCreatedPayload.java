package ma.agriflow.organization.application.event;

import java.util.UUID;
import ma.agriflow.organization.domain.Organization;

/**
 * Payload publie de {@code OrganizationCreated} (Published Language, schemaVersion 1).
 *
 * <p>Contrat : {@code contracts/asyncapi/organization-events.yaml}. Toute modification incompatible
 * impose d'incrementer la version de schema.
 */
public record OrganizationCreatedPayload(UUID organizationId, String code, String name, String status) {

    public static final String EVENT_TYPE = "OrganizationCreated";
    public static final int SCHEMA_VERSION = 1;

    public static OrganizationCreatedPayload from(Organization organization) {
        return new OrganizationCreatedPayload(
                organization.id(),
                organization.code().value(),
                organization.name().value(),
                organization.status().name());
    }
}
