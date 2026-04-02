package ma.agriflow.organization.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests du Value Object OrganizationCode : normalisation, longueur et format (RG-ORG-08). */
class OrganizationCodeTest {

    @Nested
    @DisplayName("Normalisation")
    class Normalization {

        @Test
        @DisplayName("Les espaces de bordure sont supprimes et la valeur passe en majuscules")
        void trimsAndUppercases() {
            assertThat(new OrganizationCode("  atlas  ").value()).isEqualTo("ATLAS");
        }

        @Test
        @DisplayName("Une valeur deja normalisee reste inchangee")
        void keepsAlreadyNormalizedValue() {
            assertThat(new OrganizationCode("COOP-CASA-12").value()).isEqualTo("COOP-CASA-12");
        }

        @Test
        @DisplayName("La normalisation statique s'applique sans valider la valeur")
        void staticNormalizationDoesNotValidate() {
            // Utilisee pour la recherche : /by-code/atlas doit retrouver ATLAS.
            assertThat(OrganizationCode.normalize("  farm-001 ")).isEqualTo("FARM-001");
        }

        @Test
        @DisplayName("Deux codes de casse differente sont egaux apres normalisation")
        void equalAfterNormalization() {
            assertThat(new OrganizationCode("atlas")).isEqualTo(new OrganizationCode("ATLAS"));
        }
    }

    @Nested
    @DisplayName("Codes valides")
    class ValidCodes {

        @ParameterizedTest(name = "\"{0}\" est accepte")
        @ValueSource(strings = {"ATLAS", "FARM-001", "COOP-CASA-12", "A1", "12", "X-1-Y-2"})
        void acceptsValidCodes(String code) {
            assertThat(new OrganizationCode(code).value()).isEqualTo(code);
        }

        @Test
        @DisplayName("Un code de 32 caracteres est accepte")
        void acceptsMaximumLength() {
            assertThat(new OrganizationCode("A".repeat(32)).value()).hasSize(32);
        }
    }

    @Nested
    @DisplayName("Longueur invalide")
    class InvalidLength {

        @Test
        @DisplayName("Un code d'un seul caractere est refuse")
        void rejectsTooShortCode() {
            assertThatThrownBy(() -> new OrganizationCode("A"))
                    .isInstanceOf(InvalidOrganizationCodeException.class)
                    .hasMessageContaining("entre 2 et 32");
        }

        @Test
        @DisplayName("Un code de 33 caracteres est refuse")
        void rejectsTooLongCode() {
            assertThatThrownBy(() -> new OrganizationCode("A".repeat(33)))
                    .isInstanceOf(InvalidOrganizationCodeException.class)
                    .hasMessageContaining("entre 2 et 32");
        }

        @Test
        @DisplayName("Un code compose uniquement d'espaces est refuse")
        void rejectsBlankCode() {
            assertThatThrownBy(() -> new OrganizationCode("    ")).isInstanceOf(InvalidOrganizationCodeException.class);
        }
    }

    @Nested
    @DisplayName("Format invalide")
    class InvalidFormat {

        @ParameterizedTest(name = "\"{0}\" est refuse")
        @ValueSource(
                strings = {
                    "-ATLAS", // tiret en debut
                    "ATLAS-", // tiret en fin
                    "COOP--CASA", // tirets consecutifs
                    "COOP_CASA", // underscore interdit
                    "COOP CASA", // espace interne interdit
                    "COÔP", // caractere accentue interdit
                    "COOP.CASA", // ponctuation interdite
                    "--"
                })
        void rejectsInvalidFormats(String code) {
            assertThatThrownBy(() -> new OrganizationCode(code)).isInstanceOf(InvalidOrganizationCodeException.class);
        }

        @Test
        @DisplayName("Le message distingue le probleme de format de celui de longueur")
        void formatMessageIsSpecific() {
            assertThatThrownBy(() -> new OrganizationCode("COOP--CASA"))
                    .isInstanceOf(InvalidOrganizationCodeException.class)
                    .hasMessageContaining("tirets");
        }
    }

    @Test
    @DisplayName("Un code nul est refuse")
    void rejectsNullCode() {
        assertThatThrownBy(() -> new OrganizationCode(null))
                .isInstanceOf(InvalidOrganizationCodeException.class)
                .hasMessageContaining("obligatoire");
    }
}
