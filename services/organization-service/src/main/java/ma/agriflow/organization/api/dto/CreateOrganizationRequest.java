package ma.agriflow.organization.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Corps de la requete de creation d'une organisation.
 *
 * <p>Ne contient ni identifiant, ni statut, ni horodatage : ces valeurs sont determinees par le
 * serveur et ne peuvent pas etre imposees par le client.
 *
 * <p>Les annotations de validation assurent un premier filtrage et permettent de signaler plusieurs
 * champs fautifs en une seule reponse. Les regles de fond restent portees par les Value Objects du
 * domaine, qui sont la source de verite.
 */
@Schema(description = "Donnees de creation d'une organisation")
public record CreateOrganizationRequest(
        @Schema(
                        description = "Code metier unique. Normalise en majuscules, immuable apres creation.",
                        example = "COOP-CASA-12",
                        requiredMode = Schema.RequiredMode.REQUIRED)
                @NotBlank(message = "Le code de l'organisation est obligatoire.")
                @Size(min = 2, max = 32, message = "Le code doit contenir entre 2 et 32 caracteres.")
                String code,
        @Schema(
                        description = "Nom lisible de l'organisation.",
                        example = "Cooperative de Casablanca",
                        requiredMode = Schema.RequiredMode.REQUIRED)
                @NotBlank(message = "Le nom de l'organisation est obligatoire.")
                @Size(max = 200, message = "Le nom ne peut pas depasser 200 caracteres.")
                String name) {}
