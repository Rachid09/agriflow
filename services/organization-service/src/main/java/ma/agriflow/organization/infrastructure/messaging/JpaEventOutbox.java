package ma.agriflow.organization.infrastructure.messaging;

import java.util.LinkedHashMap;
import java.util.Map;
import ma.agriflow.organization.application.event.EventOutbox;
import ma.agriflow.organization.application.event.OutboxMessage;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * Ecrit l'evenement dans {@code outbox_events}, serialise selon l'enveloppe ADR-0019.
 *
 * <p>{@code MANDATORY} : appeler l'outbox hors transaction est une erreur de programmation, qui
 * casserait la garantie d'atomicite. Elle echoue donc immediatement.
 */
@Component
public class JpaEventOutbox implements EventOutbox {

    private final OutboxEventJpaRepository repository;
    private final JsonMapper jsonMapper;

    public JpaEventOutbox(OutboxEventJpaRepository repository, JsonMapper jsonMapper) {
        this.repository = repository;
        this.jsonMapper = jsonMapper;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void append(OutboxMessage message) {
        repository.save(new OutboxEventEntity(
                message.eventId(),
                message.eventType(),
                OrganizationTopics.forEventType(message.eventType()),
                message.key(),
                jsonMapper.writeValueAsString(envelope(message)),
                message.occurredAt()));
    }

    /** Ordre des champs stable, pour des messages lisibles dans Kafka UI. */
    static Map<String, Object> envelope(OutboxMessage message) {
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("eventId", message.eventId());
        envelope.put("eventType", message.eventType());
        envelope.put("schemaVersion", message.schemaVersion());
        envelope.put("tenantId", message.tenantId());
        envelope.put("occurredAt", message.occurredAt().toString());
        envelope.put("correlationId", message.correlationId());
        envelope.put("payload", message.payload());
        return envelope;
    }
}
