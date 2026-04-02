package ma.agriflow.organization.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Horloge applicative.
 *
 * <p>Expose {@link Clock} comme dependance injectable plutot que d'appeler {@code Instant.now()}
 * directement dans le domaine. Les tests peuvent ainsi figer le temps et verifier des horodatages
 * exacts, sans tolerance approximative.
 *
 * <p>UTC est impose : les horodatages sont stockes en {@code TIMESTAMPTZ} et la configuration
 * Hibernate utilise deja ce fuseau.
 */
@Configuration
public class ClockConfiguration {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
