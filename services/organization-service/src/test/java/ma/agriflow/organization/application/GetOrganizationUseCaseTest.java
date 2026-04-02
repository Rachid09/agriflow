package ma.agriflow.organization.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import ma.agriflow.organization.application.exception.OrganizationNotFoundException;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationCode;
import ma.agriflow.organization.domain.OrganizationName;
import ma.agriflow.organization.domain.OrganizationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests du cas d'utilisation de consultation. */
class GetOrganizationUseCaseTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-09-17T09:15:30Z"), ZoneOffset.UTC);

    private InMemoryOrganizationRepository repository;
    private GetOrganizationUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryOrganizationRepository();
        useCase = new GetOrganizationUseCase(repository);
    }

    private Organization givenExistingOrganization(String code, String name) {
        Organization organization =
                Organization.create(new OrganizationCode(code), new OrganizationName(name), FIXED_CLOCK);
        return repository.save(organization);
    }

    @Test
    @DisplayName("Une organisation existante est retrouvee par son identifiant")
    void findsExistingOrganizationById() {
        Organization existing = givenExistingOrganization("ATLAS", "Atlas");

        assertThat(useCase.byId(existing.id())).isEqualTo(existing);
    }

    @Test
    @DisplayName("Un identifiant inconnu produit une erreur explicite")
    void failsOnUnknownId() {
        UUID unknownId = UUID.randomUUID();

        assertThatThrownBy(() -> useCase.byId(unknownId))
                .isInstanceOf(OrganizationNotFoundException.class)
                .hasMessageContaining(unknownId.toString());
    }

    @Test
    @DisplayName("Une organisation existante est retrouvee par son code")
    void findsExistingOrganizationByCode() {
        Organization existing = givenExistingOrganization("COOP-CASA-12", "Cooperative");

        assertThat(useCase.byCode("COOP-CASA-12")).isEqualTo(existing);
    }

    @Test
    @DisplayName("La recherche par code est insensible a la casse et aux espaces")
    void findsByCodeIgnoringCaseAndSpaces() {
        Organization existing = givenExistingOrganization("COOP-CASA-12", "Cooperative");

        assertThat(useCase.byCode("  coop-casa-12  ")).isEqualTo(existing);
    }

    @Test
    @DisplayName("Un code inconnu produit une erreur explicite")
    void failsOnUnknownCode() {
        assertThatThrownBy(() -> useCase.byCode("INCONNU"))
                .isInstanceOf(OrganizationNotFoundException.class)
                .hasMessageContaining("INCONNU");
    }

    @Test
    @DisplayName("Un code au format invalide produit une absence de resultat, pas une erreur de format")
    void treatsMalformedCodeAsNotFound() {
        // Un code impossible ne peut correspondre a aucune organisation :
        // c'est un 404, non un 400.
        assertThatThrownBy(() -> useCase.byCode("A--B")).isInstanceOf(OrganizationNotFoundException.class);
    }

    @Test
    @DisplayName("Une organisation suspendue reste consultable")
    void suspendedOrganizationRemainsReadable() {
        // RG-ORG-02 bloque les operations metier, pas la consultation.
        UUID id = UUID.randomUUID();
        Instant now = Instant.now(FIXED_CLOCK);
        Organization suspended = Organization.restore(
                id,
                new OrganizationCode("SUSPENDU"),
                new OrganizationName("Organisation suspendue"),
                OrganizationStatus.SUSPENDED,
                now,
                now);
        repository.save(suspended);

        assertThat(useCase.byId(id).status()).isEqualTo(OrganizationStatus.SUSPENDED);
    }
}
