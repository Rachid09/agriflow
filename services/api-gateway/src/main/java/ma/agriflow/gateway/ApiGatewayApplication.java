package ma.agriflow.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entree unique des API AgriFlow.
 *
 * <p>Responsabilites : routage vers les services metier, validation des jetons, propagation du
 * correlation ID, configuration CORS.
 *
 * <p>Cette application ne contient volontairement aucune regle metier et n'accede a aucune base de
 * donnees (voir docs/01-architecture/04-communications.md).
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
