package ma.agriflow.organization;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entree du microservice organization-service (bounded context Organization Management).
 *
 * <p>Etat : squelette technique du bootstrap. Aucune fonctionnalite metier n'est implementee.
 */
@SpringBootApplication
public class OrganizationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrganizationServiceApplication.class, args);
    }
}
