package ma.agriflow.organization.application.event;

import java.time.Clock;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Construit les messages d'outbox avec l'enveloppe commune (ADR-0019). */
@Component
public class DomainEventFactory {

    private final Clock clock;
    private final CorrelationIdProvider correlationIdProvider;

    public DomainEventFactory(Clock clock, CorrelationIdProvider correlationIdProvider) {
        this.clock = clock;
        this.correlationIdProvider = correlationIdProvider;
    }

    public OutboxMessage create(String eventType, int schemaVersion, UUID tenantId, UUID aggregateId, Object payload) {
        return new OutboxMessage(
                UUID.randomUUID(),
                eventType,
                schemaVersion,
                tenantId,
                clock.instant(),
                correlationIdProvider.current().orElse(null),
                aggregateId.toString(),
                payload);
    }
}
