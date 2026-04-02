package ma.agriflow.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.test.context.ActiveProfiles;

/**
 * Verifie que la configuration de routage de la gateway est correctement chargee.
 *
 * <p>Ce test s'execute sans infrastructure : ni Keycloak, ni services en aval ne sont requis. Il
 * valide la configuration, non le routage reel d'une requete (couvert par les tests d'integration).
 */
@SpringBootTest
@ActiveProfiles("test")
class GatewayRoutingConfigurationTest {

    @Autowired
    private RouteLocator routeLocator;

    @Test
    @DisplayName("Les trois services metier sont declares comme routes")
    void lesRoutesMetierSontDeclarees() {
        List<Route> routes = routeLocator.getRoutes().collectList().block();

        assertThat(routes).isNotNull();
        assertThat(routes).extracting(Route::getId).contains("organization-service", "farm-service", "crm-service");
    }

    @Test
    @DisplayName("Toutes les routes ciblent un service HTTP, jamais une base de donnees")
    void toutesLesRoutesCiblentUnServiceHttp() {
        List<Route> routes = routeLocator.getRoutes().collectList().block();

        assertThat(routes).isNotNull();
        assertThat(routes).allSatisfy(route -> assertThat(route.getUri().getScheme())
                .as("La gateway ne doit acceder a aucune base de donnees (voir architecture)")
                .isIn("http", "https", "lb"));
    }
}
