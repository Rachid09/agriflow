package ma.agriflow.organization.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests de l'enum OrganizationStatus et de ses transitions (RG-ORG-10, RG-ORG-11). */
class OrganizationStatusTest {

    @Test
    @DisplayName("Seuls ACTIVE et SUSPENDED existent")
    void onlyTwoStatuses() {
        assertThat(OrganizationStatus.values())
                .containsExactlyInAnyOrder(OrganizationStatus.ACTIVE, OrganizationStatus.SUSPENDED);
    }

    @Test
    @DisplayName("TRIAL, ARCHIVED, DELETED et PENDING ne font pas partie du domaine")
    void excludedStatusesAbsent() {
        // TRIAL relevera du domaine Subscription ; les autres ne sont pas documentes.
        assertThat(OrganizationStatus.values())
                .extracting(Enum::name)
                .doesNotContain("TRIAL", "ARCHIVED", "DELETED", "PENDING");
    }

    @Test
    @DisplayName("Le statut initial est ACTIVE")
    void initialStatusIsActive() {
        assertThat(OrganizationStatus.INITIAL_STATUS).isEqualTo(OrganizationStatus.ACTIVE);
    }

    @Test
    @DisplayName("ACTIVE peut passer a SUSPENDED")
    void activeToSuspended() {
        assertThat(OrganizationStatus.ACTIVE.canTransitionTo(OrganizationStatus.SUSPENDED))
                .isTrue();
    }

    @Test
    @DisplayName("SUSPENDED peut revenir a ACTIVE")
    void suspendedToActive() {
        assertThat(OrganizationStatus.SUSPENDED.canTransitionTo(OrganizationStatus.ACTIVE))
                .isTrue();
    }

    @Test
    @DisplayName("Une transition vers le meme statut n'est pas autorisee")
    void selfTransitionRejected() {
        assertThat(OrganizationStatus.ACTIVE.canTransitionTo(OrganizationStatus.ACTIVE))
                .isFalse();
        assertThat(OrganizationStatus.SUSPENDED.canTransitionTo(OrganizationStatus.SUSPENDED))
                .isFalse();
    }
}
