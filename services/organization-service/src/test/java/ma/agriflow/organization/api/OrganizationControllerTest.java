package ma.agriflow.organization.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import ma.agriflow.organization.application.CreateOrganizationCommand;
import ma.agriflow.organization.application.CreateOrganizationUseCase;
import ma.agriflow.organization.application.GetOrganizationUseCase;
import ma.agriflow.organization.application.exception.OrganizationNotFoundException;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationCode;
import ma.agriflow.organization.domain.OrganizationCodeAlreadyUsedException;
import ma.agriflow.organization.domain.OrganizationName;
import ma.agriflow.organization.technical.SecurityConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests de la couche web.
 *
 * <p>{@code @WebMvcTest} ne charge que la pile HTTP : les cas d'utilisation sont simules, aucune base
 * de donnees n'est requise. Les regles metier sont deja couvertes par leurs propres tests ; ici, seul
 * le contrat HTTP est verifie.
 *
 * <p>La configuration de securite reelle est importee afin que les regles d'autorisation soient
 * celles de production, et non une version permissive propre aux tests.
 */
@WebMvcTest(OrganizationController.class)
@Import({SecurityConfiguration.class, OrganizationExceptionHandler.class})
@ActiveProfiles("test")
class OrganizationControllerTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-09-17T09:15:30Z"), ZoneOffset.UTC);
    private static final String PLATFORM_ADMIN = "ROLE_" + SecurityConfiguration.PLATFORM_ADMIN_ROLE;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateOrganizationUseCase createOrganization;

    @MockitoBean
    private ma.agriflow.organization.application.ManageOrganizationStatusUseCase manageStatus;

    @MockitoBean
    private GetOrganizationUseCase getOrganization;

    private static Organization sampleOrganization() {
        return Organization.create(
                new OrganizationCode("COOP-CASA-12"), new OrganizationName("Cooperative de Casablanca"), FIXED_CLOCK);
    }

    @Test
    @DisplayName("POST valide : 201 avec en-tete Location et corps complet")
    void createReturnsCreated() throws Exception {
        Organization created = sampleOrganization();
        given(createOrganization.handle(any(CreateOrganizationCommand.class))).willReturn(created);

        mockMvc.perform(post("/api/v1/organizations")
                        .with(jwt().authorities(() -> PLATFORM_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"coop-casa-12\",\"name\":\"Cooperative de Casablanca\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/organizations/" + created.id()))
                .andExpect(jsonPath("$.id").value(created.id().toString()))
                .andExpect(jsonPath("$.code").value("COOP-CASA-12"))
                .andExpect(jsonPath("$.name").value("Cooperative de Casablanca"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    @DisplayName("POST sans code : 400 avec le champ fautif")
    void createRejectsMissingCode() throws Exception {
        mockMvc.perform(post("/api/v1/organizations")
                        .with(jwt().authorities(() -> PLATFORM_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Cooperative\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.INVALID_REQUEST))
                .andExpect(jsonPath("$.type").value("urn:agriflow:problem:invalid-request"))
                .andExpect(jsonPath("$.errors[0].field").value("code"));
    }

    @Test
    @DisplayName("POST avec un nom vide : 400")
    void createRejectsBlankName() throws Exception {
        mockMvc.perform(post("/api/v1/organizations")
                        .with(jwt().authorities(() -> PLATFORM_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"ATLAS\",\"name\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.INVALID_REQUEST));
    }

    @Test
    @DisplayName("POST avec un code au format invalide : 400 signale par le domaine")
    void createRejectsMalformedCode() throws Exception {
        willThrow(new ma.agriflow.organization.domain.InvalidOrganizationCodeException(
                        "Le code ne peut contenir que des lettres majuscules..."))
                .given(createOrganization)
                .handle(any(CreateOrganizationCommand.class));

        mockMvc.perform(post("/api/v1/organizations")
                        .with(jwt().authorities(() -> PLATFORM_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"A--B\",\"name\":\"Organisation\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("code"));
    }

    @Test
    @DisplayName("POST avec un corps JSON malforme : 400")
    void createRejectsMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/organizations")
                        .with(jwt().authorities(() -> PLATFORM_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ ceci n'est pas du JSON"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.INVALID_REQUEST));
    }

    @Test
    @DisplayName("POST avec un code deja utilise : 409")
    void createRejectsDuplicateCode() throws Exception {
        willThrow(new OrganizationCodeAlreadyUsedException(new OrganizationCode("ATLAS")))
                .given(createOrganization)
                .handle(any(CreateOrganizationCommand.class));

        mockMvc.perform(post("/api/v1/organizations")
                        .with(jwt().authorities(() -> PLATFORM_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"ATLAS\",\"name\":\"Organisation\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.ORGANIZATION_CODE_ALREADY_USED))
                .andExpect(jsonPath("$.type").value("urn:agriflow:problem:organization-code-already-used"));
    }

    @Test
    @DisplayName("GET par identifiant existant : 200")
    void getByIdReturnsOrganization() throws Exception {
        Organization existing = sampleOrganization();
        given(getOrganization.byId(existing.id())).willReturn(existing);

        mockMvc.perform(get("/api/v1/organizations/{id}", existing.id()).with(jwt().authorities(() -> PLATFORM_ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("COOP-CASA-12"));
    }

    @Test
    @DisplayName("GET par identifiant inconnu : 404")
    void getByIdReturnsNotFound() throws Exception {
        UUID unknownId = UUID.randomUUID();
        given(getOrganization.byId(unknownId)).willThrow(OrganizationNotFoundException.byId(unknownId));

        mockMvc.perform(get("/api/v1/organizations/{id}", unknownId).with(jwt().authorities(() -> PLATFORM_ADMIN)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.ORGANIZATION_NOT_FOUND))
                .andExpect(jsonPath("$.type").value("urn:agriflow:problem:organization-not-found"));
    }

    @Test
    @DisplayName("GET avec un identifiant mal forme : 400 et non 404")
    void getByIdRejectsMalformedUuid() throws Exception {
        mockMvc.perform(get("/api/v1/organizations/{id}", "pas-un-uuid").with(jwt().authorities(() -> PLATFORM_ADMIN)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.INVALID_REQUEST));
    }

    @Test
    @DisplayName("GET par code : 200, la normalisation etant assuree par le cas d'utilisation")
    void getByCodeReturnsOrganization() throws Exception {
        Organization existing = sampleOrganization();
        given(getOrganization.byCode(eq("coop-casa-12"))).willReturn(existing);

        mockMvc.perform(get("/api/v1/organizations/by-code/{code}", "coop-casa-12")
                        .with(jwt().authorities(() -> PLATFORM_ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("COOP-CASA-12"));
    }

    @Test
    @DisplayName("GET par code inconnu : 404")
    void getByCodeReturnsNotFound() throws Exception {
        given(getOrganization.byCode(any())).willThrow(OrganizationNotFoundException.byCode("INCONNU"));

        mockMvc.perform(get("/api/v1/organizations/by-code/{code}", "inconnu")
                        .with(jwt().authorities(() -> PLATFORM_ADMIN)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value(ErrorCode.ORGANIZATION_NOT_FOUND));
    }
}
