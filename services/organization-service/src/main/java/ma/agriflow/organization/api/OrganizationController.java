package ma.agriflow.organization.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import ma.agriflow.organization.api.dto.CreateOrganizationRequest;
import ma.agriflow.organization.api.dto.OrganizationResponse;
import ma.agriflow.organization.application.CreateOrganizationCommand;
import ma.agriflow.organization.application.CreateOrganizationUseCase;
import ma.agriflow.organization.application.GetOrganizationUseCase;
import ma.agriflow.organization.application.ManageOrganizationStatusUseCase;
import ma.agriflow.organization.domain.Organization;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST des organisations.
 *
 * <p>Ce controleur ne contient AUCUNE regle metier : il traduit HTTP en appels de cas d'utilisation,
 * puis le resultat en reponse HTTP. Les regles appartiennent au domaine et aux cas d'utilisation.
 *
 * <p>Il ne retourne jamais d'entite JPA : seuls des DTO franchissent la frontiere de l'API.
 *
 * <p>Les trois operations exigent le role PLATFORM_ADMIN dans cette iteration. L'acces d'un
 * utilisateur aux organisations dont il est membre sera traite avec Membership.
 */
@RestController
@RequestMapping("/api/v1/organizations")
@Tag(name = "Organizations", description = "Gestion des organisations (tenants)")
@SecurityRequirement(name = "bearer-jwt")
public class OrganizationController {

    private final CreateOrganizationUseCase createOrganization;
    private final GetOrganizationUseCase getOrganization;
    private final ManageOrganizationStatusUseCase manageStatus;

    public OrganizationController(
            CreateOrganizationUseCase createOrganization,
            GetOrganizationUseCase getOrganization,
            ManageOrganizationStatusUseCase manageStatus) {
        this.createOrganization = createOrganization;
        this.getOrganization = getOrganization;
        this.manageStatus = manageStatus;
    }

    @PostMapping("/{organizationId}/suspend")
    @Operation(summary = "Suspendre une organisation (RG-ORG-06, RG-ORG-11). Publie OrganizationSuspended.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Organisation suspendue"),
        @ApiResponse(responseCode = "404", description = "Organisation introuvable", content = @Content),
        @ApiResponse(responseCode = "409", description = "Transition interdite", content = @Content)
    })
    public OrganizationResponse suspend(@PathVariable UUID organizationId) {
        return OrganizationResponse.from(manageStatus.suspend(organizationId));
    }

    @PostMapping("/{organizationId}/reactivate")
    @Operation(summary = "Reactiver une organisation suspendue. Publie OrganizationReactivated.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Organisation reactivee"),
        @ApiResponse(responseCode = "404", description = "Organisation introuvable", content = @Content),
        @ApiResponse(responseCode = "409", description = "Transition interdite", content = @Content)
    })
    public OrganizationResponse reactivate(@PathVariable UUID organizationId) {
        return OrganizationResponse.from(manageStatus.reactivate(organizationId));
    }

    @PostMapping
    @Operation(
            summary = "Creer une organisation",
            description = "Cree une organisation avec le statut ACTIVE. Le code est normalise en majuscules "
                    + "et doit etre unique. Reserve au role PLATFORM_ADMIN.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Organisation creee"),
        @ApiResponse(responseCode = "400", description = "Requete invalide", content = @Content),
        @ApiResponse(responseCode = "401", description = "Authentification requise", content = @Content),
        @ApiResponse(responseCode = "403", description = "Role insuffisant", content = @Content),
        @ApiResponse(responseCode = "409", description = "Code deja utilise", content = @Content)
    })
    public ResponseEntity<OrganizationResponse> create(@Valid @RequestBody CreateOrganizationRequest request) {
        Organization organization =
                createOrganization.handle(new CreateOrganizationCommand(request.code(), request.name()));

        return ResponseEntity.created(URI.create("/api/v1/organizations/" + organization.id()))
                .body(OrganizationResponse.from(organization));
    }

    @GetMapping("/{organizationId}")
    @Operation(summary = "Consulter une organisation par son identifiant")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Organisation trouvee"),
        @ApiResponse(responseCode = "400", description = "Identifiant mal forme", content = @Content),
        @ApiResponse(responseCode = "401", description = "Authentification requise", content = @Content),
        @ApiResponse(responseCode = "403", description = "Role insuffisant", content = @Content),
        @ApiResponse(responseCode = "404", description = "Organisation introuvable", content = @Content)
    })
    public OrganizationResponse getById(
            @Parameter(description = "Identifiant de l'organisation", required = true) @PathVariable
                    UUID organizationId) {
        return OrganizationResponse.from(getOrganization.byId(organizationId));
    }

    @GetMapping("/by-code/{code}")
    @Operation(
            summary = "Consulter une organisation par son code",
            description = "Le code est normalise avant recherche : /by-code/atlas retrouve ATLAS.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Organisation trouvee"),
        @ApiResponse(responseCode = "401", description = "Authentification requise", content = @Content),
        @ApiResponse(responseCode = "403", description = "Role insuffisant", content = @Content),
        @ApiResponse(responseCode = "404", description = "Organisation introuvable", content = @Content)
    })
    public OrganizationResponse getByCode(
            @Parameter(description = "Code de l'organisation, insensible a la casse", example = "COOP-CASA-12")
                    @PathVariable
                    @Schema(description = "Code de l'organisation")
                    String code) {
        return OrganizationResponse.from(getOrganization.byCode(code));
    }
}
