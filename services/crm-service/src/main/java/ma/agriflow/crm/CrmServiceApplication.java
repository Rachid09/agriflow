package ma.agriflow.crm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entree du microservice crm-service (bounded context Customer Relationship Management).
 *
 * <p>Etat : squelette technique du bootstrap. Aucune fonctionnalite metier n'est implementee.
 */
@SpringBootApplication
public class CrmServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CrmServiceApplication.class, args);
    }
}
