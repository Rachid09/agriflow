package ma.agriflow.organization.application.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Evenement metier pret a etre enregistre dans l'outbox (ADR-0019, ADR-0020).
 *
 * <p>Porte l'enveloppe commune a tous les evenements. Le payload est un objet simple, serialise en
 * JSON par l'infrastructure : la couche application ignore Kafka et le format de transport.
 *
 * @param key identifiant de l'agregat, utilise comme cle Kafka pour preserver l'ordre
 */
public record OutboxMessage(
        UUID eventId,
        String eventType,
        int schemaVersion,
        UUID tenantId,
        Instant occurredAt,
        String correlationId,
        String key,
        Object payload) {

    public OutboxMessage {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(eventType, "eventType");
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(occurredAt, "occurredAt");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(payload, "payload");
        if (schemaVersion < 1) {
            throw new IllegalArgumentException("schemaVersion doit etre >= 1");
        }
    }
}
