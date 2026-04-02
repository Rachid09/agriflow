package ma.agriflow.organization.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests du Value Object OrganizationName. */
class OrganizationNameTest {

    @Test
    @DisplayName("Les espaces de bordure sont supprimes")
    void trimsSurroundingSpaces() {
        assertThat(new OrganizationName("  Cooperative du Souss  ").value()).isEqualTo("Cooperative du Souss");
    }

    @Test
    @DisplayName("Les espaces internes sont conserves")
    void keepsInnerSpaces() {
        assertThat(new OrganizationName("Cooperative du Souss").value()).isEqualTo("Cooperative du Souss");
    }

    @Test
    @DisplayName("La casse est preservee, contrairement au code")
    void preservesCase() {
        assertThat(new OrganizationName("Coopérative Agricole").value()).isEqualTo("Coopérative Agricole");
    }

    @Test
    @DisplayName("Les accents sont acceptes")
    void acceptsAccents() {
        assertThat(new OrganizationName("Coopérative de Casablanca").value()).isEqualTo("Coopérative de Casablanca");
    }

    @ParameterizedTest(name = "Un nom vide ou blanc est refuse : \"{0}\"")
    @ValueSource(strings = {"", "   ", "\t", "\n"})
    void rejectsBlankName(String name) {
        assertThatThrownBy(() -> new OrganizationName(name))
                .isInstanceOf(InvalidOrganizationNameException.class)
                .hasMessageContaining("vide");
    }

    @Test
    @DisplayName("Un nom nul est refuse")
    void rejectsNullName() {
        assertThatThrownBy(() -> new OrganizationName(null))
                .isInstanceOf(InvalidOrganizationNameException.class)
                .hasMessageContaining("obligatoire");
    }

    @Test
    @DisplayName("Un nom de 200 caracteres est accepte")
    void acceptsMaximumLength() {
        assertThat(new OrganizationName("N".repeat(200)).value()).hasSize(200);
    }

    @Test
    @DisplayName("Un nom de 201 caracteres est refuse")
    void rejectsTooLongName() {
        assertThatThrownBy(() -> new OrganizationName("N".repeat(201)))
                .isInstanceOf(InvalidOrganizationNameException.class)
                .hasMessageContaining("200");
    }

    @Test
    @DisplayName("La longueur maximale est evaluee apres suppression des espaces de bordure")
    void lengthEvaluatedAfterTrim() {
        assertThat(new OrganizationName("  " + "N".repeat(200) + "  ").value()).hasSize(200);
    }
}
