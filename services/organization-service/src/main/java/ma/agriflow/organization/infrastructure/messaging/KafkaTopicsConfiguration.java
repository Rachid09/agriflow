package ma.agriflow.organization.infrastructure.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

/**
 * Declaration explicite des topics produits par ce service (ADR-0017, ADR-0019).
 *
 * <p>La creation automatique est desactivee cote broker : un topic absent ici n'existe pas.
 */
@Configuration
public class KafkaTopicsConfiguration {

    @Bean
    KafkaAdmin.NewTopics organizationTopics(
            @Value("${agriflow.kafka.topics.partitions:3}") int partitions,
            @Value("${agriflow.kafka.topics.replicas:1}") short replicas) {
        return new KafkaAdmin.NewTopics(OrganizationTopics.all().stream()
                .map(topic -> TopicBuilder.name(topic)
                        .partitions(partitions)
                        .replicas(replicas)
                        .build())
                .toArray(NewTopic[]::new));
    }
}
