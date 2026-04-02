package ma.agriflow.organization;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

/**
 * Verifie que le contexte Spring demarre avec la configuration du service.
 *
 * <p>Ce test s'execute sans infrastructure (ni PostgreSQL, ni Keycloak) grace au profil {@code test},
 * afin que {@code mvn test} reste executable sur un poste sans Docker.
 */
@SpringBootTest
@ActiveProfiles("test")
class OrganizationServiceApplicationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    @DisplayName("Le contexte applicatif demarre correctement")
    void contexteApplicatifDemarre() {
        assertThat(applicationContext).isNotNull();
        assertThat(applicationContext.getEnvironment().getProperty("spring.application.name"))
                .isEqualTo("organization-service");
    }
}
