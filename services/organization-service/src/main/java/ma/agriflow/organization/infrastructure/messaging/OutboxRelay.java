package ma.agriflow.organization.infrastructure.messaging;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Relais de l'outbox vers Kafka (ADR-0020).
 *
 * <p>Garantie : au moins une fois. Un envoi peut reussir sans que {@code published_at} soit enregistre
 * (arret entre les deux) : l'evenement sera republie, et les consommateurs le dedupliqueront sur
 * {@code eventId}.
 */
@Component
@ConditionalOnProperty(name = "agriflow.outbox.relay.enabled", havingValue = "true", matchIfMissing = true)
public class OutboxRelay {

    public static final String EVENT_TYPE_HEADER = "eventType";
    public static final String EVENT_ID_HEADER = "eventId";

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxEventJpaRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final Clock clock;
    private final int batchSize;
    private final long sendTimeoutMs;
    private final Duration retention;

    public OutboxRelay(
            OutboxEventJpaRepository repository,
            KafkaTemplate<String, String> kafkaTemplate,
            Clock clock,
            @Value("${agriflow.outbox.relay.batch-size:100}") int batchSize,
            @Value("${agriflow.outbox.relay.send-timeout-ms:5000}") long sendTimeoutMs,
            @Value("${agriflow.outbox.retention:P7D}") Duration retention) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.clock = clock;
        this.batchSize = batchSize;
        this.sendTimeoutMs = sendTimeoutMs;
        this.retention = retention;
    }

    /** @return nombre d'evenements publies dans ce lot */
    @Scheduled(fixedDelayString = "${agriflow.outbox.relay.poll-interval-ms:1000}")
    @Transactional
    public int publishPending() {
        List<OutboxEventEntity> batch = repository.lockPendingBatch(batchSize);
        int published = 0;
        for (OutboxEventEntity event : batch) {
            try {
                ProducerRecord<String, String> record =
                        new ProducerRecord<>(event.getTopic(), event.getMessageKey(), event.getPayload());
                record.headers().add(EVENT_TYPE_HEADER, event.getEventType().getBytes());
                record.headers().add(EVENT_ID_HEADER, event.getId().toString().getBytes());
                kafkaTemplate.send(record).get(sendTimeoutMs, TimeUnit.MILLISECONDS);
                event.markPublished(clock.instant());
                published++;
            } catch (Exception exception) {
                if (exception instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }
                event.markFailed(exception.toString());
                log.warn(
                        "Publication de l'evenement {} ({}) en echec, tentative {}",
                        event.getId(),
                        event.getEventType(),
                        event.getAttempts());
                // Arret du lot : publier les suivants casserait l'ordre par agregat.
                break;
            }
        }
        if (published > 0) {
            log.debug("{} evenement(s) publie(s) depuis l'outbox", published);
        }
        return published;
    }

    @Scheduled(cron = "${agriflow.outbox.cleanup-cron:0 0 3 * * *}")
    @Transactional
    public int purgePublished() {
        return repository.deletePublishedBefore(clock.instant().minus(retention));
    }
}
