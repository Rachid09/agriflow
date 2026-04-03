package ma.agriflow.organization.infrastructure.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

/** Tests du relais outbox → Kafka, avec un KafkaTemplate simule. */
class OutboxRelayTest {

    private static final Instant NOW = Instant.parse("2026-09-17T10:00:00Z");

    private OutboxEventJpaRepository repository;
    private KafkaTemplate<String, String> kafkaTemplate;
    private OutboxRelay relay;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        repository = mock(OutboxEventJpaRepository.class);
        kafkaTemplate = mock(KafkaTemplate.class);
        relay = new OutboxRelay(
                repository, kafkaTemplate, Clock.fixed(NOW, ZoneOffset.UTC), 100, 1000, Duration.ofDays(7));
    }

    private static OutboxEventEntity pending(String key) {
        return new OutboxEventEntity(
                UUID.randomUUID(),
                "OrganizationCreated",
                OrganizationTopics.ORGANIZATION_CREATED,
                key,
                "{\"k\":\"" + key + "\"}",
                NOW.minusSeconds(5));
    }

    @Test
    @DisplayName("Les evenements en attente sont publies avec topic, cle et en-tetes, puis marques publies")
    @SuppressWarnings("unchecked")
    void publishesPendingEvents() {
        OutboxEventEntity first = pending("a");
        OutboxEventEntity second = pending("b");
        when(repository.lockPendingBatch(100)).thenReturn(List.of(first, second));
        when(kafkaTemplate.send(any(ProducerRecord.class)))
                .thenReturn(CompletableFuture.completedFuture(mock(SendResult.class)));

        int published = relay.publishPending();

        assertThat(published).isEqualTo(2);
        assertThat(first.getPublishedAt()).isEqualTo(NOW);
        assertThat(second.getPublishedAt()).isEqualTo(NOW);

        ArgumentCaptor<ProducerRecord<String, String>> captor = ArgumentCaptor.forClass(ProducerRecord.class);
        verify(kafkaTemplate, times(2)).send(captor.capture());
        ProducerRecord<String, String> record = captor.getAllValues().getFirst();
        assertThat(record.topic()).isEqualTo(OrganizationTopics.ORGANIZATION_CREATED);
        assertThat(record.key()).isEqualTo("a");
        assertThat(record.value()).isEqualTo("{\"k\":\"a\"}");
        assertThat(new String(record.headers().lastHeader("eventType").value())).isEqualTo("OrganizationCreated");
        assertThat(new String(record.headers().lastHeader("eventId").value()))
                .isEqualTo(first.getId().toString());
    }

    @Test
    @DisplayName("Un echec d'envoi est enregistre et interrompt le lot pour preserver l'ordre")
    @SuppressWarnings("unchecked")
    void stopsBatchOnFailure() {
        OutboxEventEntity first = pending("a");
        OutboxEventEntity second = pending("b");
        when(repository.lockPendingBatch(100)).thenReturn(List.of(first, second));
        when(kafkaTemplate.send(any(ProducerRecord.class)))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker indisponible")));

        int published = relay.publishPending();

        assertThat(published).isZero();
        assertThat(first.getPublishedAt()).isNull();
        assertThat(first.getAttempts()).isEqualTo(1);
        assertThat(first.getLastError()).contains("broker indisponible");
        assertThat(second.getAttempts()).isZero();
        verify(kafkaTemplate, times(1)).send(any(ProducerRecord.class));
    }

    @Test
    @DisplayName("Un lot vide ne produit aucun envoi")
    @SuppressWarnings("unchecked")
    void emptyBatch() {
        when(repository.lockPendingBatch(100)).thenReturn(List.of());

        assertThat(relay.publishPending()).isZero();
        verify(kafkaTemplate, times(0)).send(any(ProducerRecord.class));
    }

    @Test
    @DisplayName("La purge supprime les evenements publies avant la retention")
    void purgesPublishedEvents() {
        when(repository.deletePublishedBefore(NOW.minus(Duration.ofDays(7)))).thenReturn(3);

        assertThat(relay.purgePublished()).isEqualTo(3);
    }
}
