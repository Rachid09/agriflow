package ma.agriflow.organization.infrastructure.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;
import ma.agriflow.organization.application.event.OrganizationCreatedPayload;
import ma.agriflow.organization.application.event.OutboxMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Verifie que l'enveloppe serialisee respecte le contrat AsyncAPI (ADR-0019). */
class EnvelopeAndTopicsTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    @DisplayName("L'enveloppe JSON contient tous les champs du contrat")
    void envelopeMatchesContract() {
        UUID id = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        OutboxMessage message = new OutboxMessage(
                eventId,
                "OrganizationCreated",
                1,
                id,
                Instant.parse("2026-09-17T09:15:30Z"),
                "corr-1",
                id.toString(),
                new OrganizationCreatedPayload(id, "ATLAS", "Atlas", "ACTIVE"));

        JsonNode json = jsonMapper.readTree(jsonMapper.writeValueAsString(JpaEventOutbox.envelope(message)));

        assertThat(json.get("eventId").asString()).isEqualTo(eventId.toString());
        assertThat(json.get("eventType").asString()).isEqualTo("OrganizationCreated");
        assertThat(json.get("schemaVersion").asInt()).isEqualTo(1);
        assertThat(json.get("tenantId").asString()).isEqualTo(id.toString());
        assertThat(json.get("occurredAt").asString()).isEqualTo("2026-09-17T09:15:30Z");
        assertThat(json.get("correlationId").asString()).isEqualTo("corr-1");
        assertThat(json.get("payload").get("organizationId").asString()).isEqualTo(id.toString());
        assertThat(json.get("payload").get("code").asString()).isEqualTo("ATLAS");
        assertThat(json.get("payload").get("status").asString()).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("Le topic suit la convention agriflow.<contexte>.<evenement>")
    void topicNaming() {
        assertThat(OrganizationTopics.forEventType("OrganizationCreated"))
                .isEqualTo("agriflow.organization.organization-created");
    }

    @Test
    @DisplayName("Un type d'evenement sans topic declare est refuse")
    void unknownEventType() {
        assertThatThrownBy(() -> OrganizationTopics.forEventType("Unknown"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
