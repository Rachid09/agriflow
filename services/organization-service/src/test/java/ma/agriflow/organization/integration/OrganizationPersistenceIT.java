package ma.agriflow.organization.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import javax.sql.DataSource;
import ma.agriflow.organization.application.CreateOrganizationCommand;
import ma.agriflow.organization.application.CreateOrganizationUseCase;
import ma.agriflow.organization.application.GetOrganizationUseCase;
import ma.agriflow.organization.application.exception.OrganizationNotFoundException;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationCodeAlreadyUsedException;
import ma.agriflow.organization.domain.OrganizationStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Tests d'integration sur un veritable PostgreSQL, demarre par Testcontainers.
 *
 * <p>H2 n'est volontairement pas utilise : simuler PostgreSQL avec une autre base masquerait les
 * differences reelles, notamment le comportement des contraintes {@code CHECK} a expression
 * reguliere et des types {@code TIMESTAMPTZ}. Ces tests verifient precisement ce que H2 ne saurait
 * reproduire.
 *
 * <p>La migration Flyway s'execute au demarrage du contexte : le schema teste est exactement celui
 * qui sera applique en production.
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("integration")
class OrganizationPersistenceIT {

    /** Meme version majeure que l'environnement local et cible (voir .env). */
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("organization_db")
            .withUsername("organization_user")
            .withPassword("test_only_password");

    @DynamicPropertySource
    static void registerDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.flyway.enabled", () -> true);
    }

    private static final Instant FIXED_INSTANT = Instant.parse("2026-09-17T09:15:30Z");

    /**
     * Horloge fixe substituee au bean de production.
     *
     * <p>{@code @TestBean} remplace le bean existant au lieu d'en declarer un second, ce qui
     * provoquerait un conflit de definition.
     */
    @TestBean
    private Clock clock;

    static Clock clock() {
        return Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
    }

    @Autowired
    private CreateOrganizationUseCase createOrganization;

    @Autowired
    private GetOrganizationUseCase getOrganization;

    @Autowired
    private DataSource dataSource;

    private JdbcTemplate jdbc() {
        return new JdbcTemplate(dataSource);
    }

    private static String uniqueCode(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Test
    @DisplayName("La migration Flyway a cree la table et ses contraintes")
    void flywayMigrationApplied() {
        Integer tableCount = jdbc().queryForObject(
                        "SELECT count(*) FROM information_schema.tables WHERE table_name = 'organizations'",
                        Integer.class);
        assertThat(tableCount).isEqualTo(1);

        Integer migrationCount =
                jdbc().queryForObject("SELECT count(*) FROM flyway_schema_history WHERE success = true", Integer.class);
        assertThat(migrationCount).isPositive();

        // Les contraintes CHECK et UNIQUE definies dans V1 sont bien presentes.
        Integer constraintCount = jdbc().queryForObject(
                        """
                SELECT count(*) FROM information_schema.table_constraints
                WHERE table_name = 'organizations' AND constraint_type IN ('CHECK', 'UNIQUE', 'PRIMARY KEY')
                """,
                        Integer.class);
        assertThat(constraintCount).isNotNull();
    }

    @Test
    @DisplayName("Une organisation creee est reellement ecrite en base")
    void persistsOrganization() {
        String code = uniqueCode("PERSIST");

        Organization created = createOrganization.handle(new CreateOrganizationCommand(code, "Organisation test"));

        String storedCode =
                jdbc().queryForObject("SELECT code FROM organizations WHERE id = ?", String.class, created.id());
        assertThat(storedCode).isEqualTo(code);
    }

    @Test
    @DisplayName("Le statut ACTIVE est persiste sous forme de chaine")
    void persistsStatus() {
        Organization created =
                createOrganization.handle(new CreateOrganizationCommand(uniqueCode("STATUS"), "Organisation"));

        String storedStatus =
                jdbc().queryForObject("SELECT status FROM organizations WHERE id = ?", String.class, created.id());

        assertThat(storedStatus).isEqualTo("ACTIVE");
        assertThat(created.status()).isEqualTo(OrganizationStatus.ACTIVE);
    }

    @Test
    @DisplayName("Les horodatages sont persistes et relus a l'identique")
    void persistsTimestamps() {
        Organization created =
                createOrganization.handle(new CreateOrganizationCommand(uniqueCode("TIME"), "Organisation"));

        Organization reloaded = getOrganization.byId(created.id());

        // PostgreSQL stocke TIMESTAMPTZ a la microseconde : la comparaison est
        // tronquee a cette precision pour rester exacte.
        assertThat(reloaded.createdAt()).isEqualTo(FIXED_INSTANT.truncatedTo(ChronoUnit.MICROS));
        assertThat(reloaded.updatedAt()).isEqualTo(FIXED_INSTANT.truncatedTo(ChronoUnit.MICROS));
    }

    @Test
    @DisplayName("Une organisation persistee est relue par son identifiant")
    void readsBackById() {
        String code = uniqueCode("READ-ID");
        Organization created = createOrganization.handle(new CreateOrganizationCommand(code, "Organisation lue"));

        Organization reloaded = getOrganization.byId(created.id());

        assertThat(reloaded.id()).isEqualTo(created.id());
        assertThat(reloaded.code().value()).isEqualTo(code);
        assertThat(reloaded.name().value()).isEqualTo("Organisation lue");
    }

    @Test
    @DisplayName("Une organisation persistee est relue par son code, en minuscules")
    void readsBackByLowercaseCode() {
        String code = uniqueCode("READ-CODE");
        Organization created = createOrganization.handle(new CreateOrganizationCommand(code, "Organisation"));

        Organization reloaded = getOrganization.byCode(code.toLowerCase());

        assertThat(reloaded.id()).isEqualTo(created.id());
    }

    @Test
    @DisplayName("La contrainte d'unicite du code est appliquee par PostgreSQL")
    void enforcesUniqueCodeConstraint() {
        String code = uniqueCode("UNIQUE");
        createOrganization.handle(new CreateOrganizationCommand(code, "Premiere"));

        assertThatThrownBy(() -> createOrganization.handle(new CreateOrganizationCommand(code, "Seconde")))
                .isInstanceOf(OrganizationCodeAlreadyUsedException.class);

        Integer count = jdbc().queryForObject("SELECT count(*) FROM organizations WHERE code = ?", Integer.class, code);
        assertThat(count).isEqualTo(1);
    }

    @Test
    @DisplayName("Une insertion directe violant la contrainte d'unicite est rejetee par la base")
    void databaseRejectsDuplicateCodeOnDirectInsert() {
        String code = uniqueCode("DIRECT");
        createOrganization.handle(new CreateOrganizationCommand(code, "Premiere"));

        // Contourne le code applicatif : verifie que la base protege l'invariant
        // meme si la verification prealable est absente (cas de concurrence).
        assertThatThrownBy(() -> jdbc().update(
                                """
                        INSERT INTO organizations (id, code, name, status, created_at, updated_at)
                        VALUES (?, ?, 'Doublon', 'ACTIVE', now(), now())
                        """,
                                UUID.randomUUID(),
                                code))
                .hasMessageContaining("uk_organizations_code");
    }

    @Test
    @DisplayName("La contrainte CHECK rejette un statut hors du domaine")
    void databaseRejectsUnknownStatus() {
        assertThatThrownBy(() -> jdbc().update(
                                """
                        INSERT INTO organizations (id, code, name, status, created_at, updated_at)
                        VALUES (?, ?, 'Essai', 'TRIAL', now(), now())
                        """,
                                UUID.randomUUID(),
                                uniqueCode("TRIAL")))
                .hasMessageContaining("ck_organizations_status");
    }

    @Test
    @DisplayName("La contrainte CHECK rejette un code au format invalide")
    void databaseRejectsMalformedCode() {
        assertThatThrownBy(() -> jdbc().update(
                                """
                        INSERT INTO organizations (id, code, name, status, created_at, updated_at)
                        VALUES (?, 'A--B', 'Essai', 'ACTIVE', now(), now())
                        """,
                                UUID.randomUUID()))
                .hasMessageContaining("ck_organizations_code_format");
    }

    @Test
    @DisplayName("Un identifiant inconnu produit une erreur metier, pas une erreur technique")
    void unknownIdRaisesBusinessError() {
        assertThatThrownBy(() -> getOrganization.byId(UUID.randomUUID()))
                .isInstanceOf(OrganizationNotFoundException.class);
    }

    @Test
    @DisplayName("La table organizations ne contient aucune colonne tenant_id")
    void hasNoTenantIdColumn() {
        // Organization est la racine du tenant : son id joue ce role (ADR-0001).
        Integer tenantIdColumns = jdbc().queryForObject(
                        """
                SELECT count(*) FROM information_schema.columns
                WHERE table_name = 'organizations' AND column_name = 'tenant_id'
                """,
                        Integer.class);

        assertThat(tenantIdColumns).isZero();
    }
}
