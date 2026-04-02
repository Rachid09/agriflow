package ma.agriflow.organization.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationStatus;

/**
 * Representation d'une organisation exposee par l'API.
 *
 * <p>DTO distinct du modele de domaine et de l'entite JPA : l'API possede son propre contrat, qui
 * peut evoluer independamment du modele interne. Exposer directement une entite JPA lierait le
 * contrat public au schema de la base.
 */
@Schema(description = "Organisation")
public record OrganizationResponse(
        @Schema(description = "Identifiant de l'organisation, utilise comme tenantId par les autres services") UUID id,
        @Schema(description = "Code metier unique", example = "COOP-CASA-12") String code,
        @Schema(description = "Nom de l'organisation", example = "Cooperative de Casablanca") String name,
        @Schema(description = "Etat operationnel") OrganizationStatus status,
        @Schema(description = "Date de creation (UTC)") Instant createdAt,
        @Schema(description = "Date de derniere modification (UTC)") Instant updatedAt) {

    public static OrganizationResponse from(Organization organization) {
        return new OrganizationResponse(
                organization.id(),
                organization.code().value(),
                organization.name().value(),
                organization.status(),
                organization.createdAt(),
                organization.updatedAt());
    }
}
