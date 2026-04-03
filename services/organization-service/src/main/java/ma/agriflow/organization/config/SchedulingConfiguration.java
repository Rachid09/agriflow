package ma.agriflow.organization.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Active les taches planifiees (relais et purge de l'outbox, ADR-0020). */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "agriflow.outbox.relay.enabled", havingValue = "true", matchIfMissing = true)
public class SchedulingConfiguration {}
