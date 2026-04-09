package ma.agriflow.farm.infrastructure.messaging;

import java.util.stream.Stream;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.DeserializationException;
import org.springframework.util.backoff.ExponentialBackOff;

/**
 * Topics et gestion d'erreur des consommateurs (ADR-0019, ADR-0022).
 *
 * <p>Un message en echec est rejoue avec un backoff exponentiel, puis publie sur {@code <topic>.dlt}
 * pour investigation. Il ne bloque jamais la partition. Un message illisible part directement en
 * DLT : le rejouer ne le rendra pas lisible.
 */
@Configuration
public class KafkaConfiguration {

    @Bean
    KafkaAdmin.NewTopics farmTopics(
            @Value("${agriflow.kafka.topics.partitions:3}") int partitions,
            @Value("${agriflow.kafka.topics.replicas:1}") short replicas) {
        // Topics produits, et DLT des topics consommes (cree par le consommateur, ADR-0019).
        return new KafkaAdmin.NewTopics(Stream.concat(
                        FarmTopics.produced().stream(),
                        FarmTopics.CONSUMED.stream().map(topic -> topic + FarmTopics.DLT_SUFFIX))
                .map(topic -> TopicBuilder.name(topic)
                        .partitions(partitions)
                        .replicas(replicas)
                        .build())
                .toArray(NewTopic[]::new));
    }

    @Bean
    DefaultErrorHandler kafkaErrorHandler(
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${agriflow.kafka.consumer.max-retries:4}") int maxRetries,
            @Value("${agriflow.kafka.consumer.initial-interval-ms:1000}") long initialInterval,
            @Value("${agriflow.kafka.consumer.multiplier:2.0}") double multiplier) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate, (record, exception) -> new TopicPartition(record.topic() + FarmTopics.DLT_SUFFIX, -1));
        ExponentialBackOff backOff = new ExponentialBackOff(initialInterval, multiplier);
        backOff.setMaxAttempts(maxRetries);
        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, backOff);
        handler.addNotRetryableExceptions(
                MalformedEventException.class, DeserializationException.class, IllegalArgumentException.class);
        return handler;
    }
}
