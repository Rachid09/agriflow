package ma.agriflow.organization.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests de l'agregat Organization.
 *
 * <p>L'horloge est fixe : les assertions sur les horodatages sont exactes et reproductibles, sans
 * tolerance approximative.
 */
class OrganizationTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-09-17T09:15:30Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);

    private static final OrganizationCode CODE = new OrganizationCode("COOP-CASA-12");
    private static final OrganizationName NAME = new OrganizationName("Cooperative de Casablanca");

    @Nested
    @DisplayName("Creation")
    class Creation {

        @Test
        @DisplayName("Une organisation valide est creee avec tous ses attributs")
        void createsValidOrganization() {
            Organization organization = Organization.create(CODE, NAME, FIXED_CLOCK);

            assertThat(organization.id()).isNotNull();
            assertThat(organization.code()).isEqualTo(CODE);
            assertThat(organization.name()).isEqualTo(NAME);
        }

        @Test
        @DisplayName("L'identifiant est genere cote serveur et differe a chaque creation")
        void generatesServerSideIdentifier() {
            Organization first = Organization.create(CODE, NAME, FIXED_CLOCK);
            Organization second = Organization.create(new OrganizationCode("ATLAS"), NAME, FIXED_CLOCK);

            assertThat(first.id()).isNotNull().isNotEqualTo(second.id());
        }

        @Test
        @DisplayName("Le statut initial est ACTIVE et n'est pas parametrable")
        void initialStatusIsActive() {
            Organization organization = Organization.create(CODE, NAME, FIXED_CLOCK);

            assertThat(organization.status()).isEqualTo(OrganizationStatus.ACTIVE);
            assertThat(organization.isActive()).isTrue();
        }

        @Test
        @DisplayName("Les horodatages sont generes cote serveur et identiques a la creation")
        void generatesServerSideTimestamps() {
            Organization organization = Organization.create(CODE, NAME, FIXED_CLOCK);

            assertThat(organization.createdAt()).isEqualTo(FIXED_INSTANT);
            assertThat(organization.updatedAt()).isEqualTo(FIXED_INSTANT);
        }

        @Test
        @DisplayName("L'horloge est obligatoire")
        void clockIsRequired() {
            assertThatThrownBy(() -> Organization.create(CODE, NAME, null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("horloge");
        }

        @Test
        @DisplayName("La normalisation des Value Objects s'applique a la creation")
        void appliesValueObjectNormalization() {
            Organization organization = Organization.create(
                    new OrganizationCode("  coop-casa-12 "), new OrganizationName("  Cooperative  "), FIXED_CLOCK);

            assertThat(organization.code().value()).isEqualTo("COOP-CASA-12");
            assertThat(organization.name().value()).isEqualTo("Cooperative");
        }
    }

    @Nested
    @DisplayName("Reconstitution depuis la persistance")
    class Restoration {

        @Test
        @DisplayName("Une organisation persistee est reconstituee a l'identique")
        void restoresFaithfully() {
            UUID id = UUID.randomUUID();
            Instant createdAt = Instant.parse("2026-01-01T00:00:00Z");
            Instant updatedAt = Instant.parse("2026-06-15T12:30:00Z");

            Organization organization =
                    Organization.restore(id, CODE, NAME, OrganizationStatus.SUSPENDED, createdAt, updatedAt);

            assertThat(organization.id()).isEqualTo(id);
            assertThat(organization.status()).isEqualTo(OrganizationStatus.SUSPENDED);
            assertThat(organization.createdAt()).isEqualTo(createdAt);
            assertThat(organization.updatedAt()).isEqualTo(updatedAt);
            assertThat(organization.isActive()).isFalse();
        }

        @Test
        @DisplayName("Une date de modification anterieure a la creation est refusee")
        void rejectsInconsistentDates() {
            Instant createdAt = Instant.parse("2026-06-15T12:30:00Z");
            Instant earlierUpdatedAt = Instant.parse("2026-01-01T00:00:00Z");

            assertThatThrownBy(() -> Organization.restore(
                            UUID.randomUUID(), CODE, NAME, OrganizationStatus.ACTIVE, createdAt, earlierUpdatedAt))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("anterieure");
        }

        @Test
        @DisplayName("Un attribut obligatoire manquant est refuse")
        void rejectsMissingAttribute() {
            assertThatThrownBy(() -> Organization.restore(
                            null, CODE, NAME, OrganizationStatus.ACTIVE, FIXED_INSTANT, FIXED_INSTANT))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("Identite")
    class Identity {

        @Test
        @DisplayName("Deux organisations de meme identifiant sont egales")
        void equalById() {
            UUID id = UUID.randomUUID();

            Organization first =
                    Organization.restore(id, CODE, NAME, OrganizationStatus.ACTIVE, FIXED_INSTANT, FIXED_INSTANT);
            Organization second = Organization.restore(
                    id,
                    new OrganizationCode("OTHER-CODE"),
                    new OrganizationName("Autre nom"),
                    OrganizationStatus.SUSPENDED,
                    FIXED_INSTANT,
                    FIXED_INSTANT);

            // Entite et non Value Object : l'identite ne depend pas des attributs.
            assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
        }

        @Test
        @DisplayName("Deux organisations d'identifiants differents ne sont pas egales")
        void notEqualWithDifferentIds() {
            Organization first = Organization.create(CODE, NAME, FIXED_CLOCK);
            Organization second = Organization.create(CODE, NAME, FIXED_CLOCK);

            assertThat(first).isNotEqualTo(second);
        }
    }

    @Test
    @DisplayName("Aucune operation ne permet de modifier le code (immuabilite RG-ORG-09)")
    void codeIsImmutable() {
        boolean mutatorPresent = Arrays.stream(Organization.class.getMethods())
                .anyMatch(method -> method.getName().toLowerCase().matches(".*(set|change|update).*code.*"));

        assertThat(mutatorPresent)
                .as("Organization ne doit exposer aucune methode de modification du code")
                .isFalse();
    }
}
