package ma.agriflow.farm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entree du microservice farm-service (bounded context Farm Management).
 *
 * <p>Etat : squelette technique du bootstrap. Aucune fonctionnalite metier n'est implementee.
 */
@SpringBootApplication
public class FarmServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FarmServiceApplication.class, args);
    }
}
