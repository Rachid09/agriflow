package ma.agriflow.organization.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import ma.agriflow.organization.application.CreateOrganizationCommand;
import ma.agriflow.organization.application.CreateOrganizationUseCase;
import ma.agriflow.organization.application.GetOrganizationUseCase;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationCode;
import ma.agriflow.organization.domain.OrganizationName;
import ma.agriflow.organization.technical.SecurityConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests d'autorisation des endpoints d'organisation.
 *
 * <p>Verifie la distinction entre 401 et 403 :
 *
 * <ul>
 *   <li><b>401 Unauthorized</b> — l'appelant n'est pas authentifie : aucun jeton, ou jeton invalide.
 *       Le serveur ne sait pas qui il est.
 *   <li><b>403 Forbidden</b> — l'appelant est authentifie, mais ses droits sont insuffisants. Le
 *       serveur sait qui il est, et le lui refuse.
 * </ul>
 *
 * <p>Presenter a nouveau des identifiants corrige un 401, jamais un 403.
 */
@WebMvcTest(OrganizationController.class)
@Import({SecurityConfiguration.class, OrganizationExceptionHandler.class})
@ActiveProfiles("test")
class OrganizationSecurityTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-09-17T09:15:30Z"), ZoneOffset.UTC);
    private static final String PLATFORM_ADMIN = "ROLE_" + SecurityConfiguration.PLATFORM_ADMIN_ROLE;
    private static final String SIMPLE_USER = "ROLE_agriflow-user";

    private static final String VALID_BODY = "{\"code\":\"ATLAS\",\"name\":\"Organisation\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateOrganizationUseCase createOrganization;

    @MockitoBean
    private ma.agriflow.organization.application.ManageOrganizationStatusUseCase manageStatus;

    @MockitoBean
    private GetOrganizationUseCase getOrganization;

    @Nested
    @DisplayName("Sans authentification : 401")
    class Unauthenticated {

        @Test
        @DisplayName("POST sans jeton est refuse")
        void postWithoutTokenIsUnauthorized() throws Exception {
            mockMvc.perform(post("/api/v1/organizations")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isUnauthorized());

            // La requete ne doit jamais atteindre la couche metier.
            verify(createOrganization, never()).handle(any());
        }

        @Test
        @DisplayName("GET par identifiant sans jeton est refuse")
        void getByIdWithoutTokenIsUnauthorized() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{id}", UUID.randomUUID()))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("GET par code sans jeton est refuse")
        void getByCodeWithoutTokenIsUnauthorized() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/by-code/{code}", "ATLAS"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("Authentifie mais sans le role requis : 403")
    class InsufficientRole {

        @Test
        @DisplayName("POST avec le seul role agriflow-user est refuse")
        void postWithSimpleUserIsForbidden() throws Exception {
            mockMvc.perform(post("/api/v1/organizations")
                            .with(jwt().authorities(() -> SIMPLE_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isForbidden());

            verify(createOrganization, never()).handle(any());
        }

        @Test
        @DisplayName("GET par identifiant avec le seul role agriflow-user est refuse")
        void getByIdWithSimpleUserIsForbidden() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{id}", UUID.randomUUID())
                            .with(jwt().authorities(() -> SIMPLE_USER)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("GET par code avec le seul role agriflow-user est refuse")
        void getByCodeWithSimpleUserIsForbidden() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/by-code/{code}", "ATLAS")
                            .with(jwt().authorities(() -> SIMPLE_USER)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Un jeton sans aucun role est refuse")
        void tokenWithoutAnyRoleIsForbidden() throws Exception {
            mockMvc.perform(post("/api/v1/organizations")
                            .with(jwt())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("Avec le role PLATFORM_ADMIN : acces autorise")
    class PlatformAdmin {

        @Test
        @DisplayName("POST est accepte")
        void postIsAllowed() throws Exception {
            Organization created = Organization.create(
                    new OrganizationCode("ATLAS"), new OrganizationName("Organisation"), FIXED_CLOCK);
            given(createOrganization.handle(any(CreateOrganizationCommand.class)))
                    .willReturn(created);

            mockMvc.perform(post("/api/v1/organizations")
                            .with(jwt().authorities(() -> PLATFORM_ADMIN))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_BODY))
                    .andExpect(status().isCreated());

            verify(createOrganization).handle(any(CreateOrganizationCommand.class));
        }

        @Test
        @DisplayName("GET par identifiant est accepte")
        void getByIdIsAllowed() throws Exception {
            Organization existing = Organization.create(
                    new OrganizationCode("ATLAS"), new OrganizationName("Organisation"), FIXED_CLOCK);
            given(getOrganization.byId(any())).willReturn(existing);

            mockMvc.perform(get("/api/v1/organizations/{id}", existing.id())
                            .with(jwt().authorities(() -> PLATFORM_ADMIN)))
                    .andExpect(status().isOk());
        }
    }
}
