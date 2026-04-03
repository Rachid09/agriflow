package ma.agriflow.organization.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import ma.agriflow.organization.application.CreateOrganizationCommand;
import ma.agriflow.organization.application.CreateOrganizationUseCase;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.infrastructure.messaging.OrganizationTopics;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Chaine complete : cas d'utilisation → outbox (PostgreSQL) → relais → topic Kafka (ADR-0020).
 *
 * <p>Necessite Docker.
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("integration")
class OutboxKafkaIT {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("organization_db")
            .withUsername("organization_user")
            .withPassword("test_only_password");

    /** Meme image que l'environnement local (ADR-0017). */
    @Container
    static final KafkaContainer KAFKA =
            new KafkaContainer("apache/kafka:4.3.1").withEnv("KAFKA_AUTO_CREATE_TOPICS_ENABLE", "false");

    @DynamicPropertySource
    static void registerInfrastructure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("agriflow.outbox.relay.enabled", () -> true);
        registry.add("agriflow.outbox.relay.poll-interval-ms", () -> 200);
    }

    @Autowired
    private CreateOrganizationUseCase createOrganization;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    @DisplayName("Une organisation creee produit un OrganizationCreated sur Kafka et l'outbox est marquee publiee")
    void organizationCreatedReachesKafka() {
        Organization created = createOrganization.handle(new CreateOrganizationCommand("KAFKA-IT", "Kafka IT"));

        List<ConsumerRecord<String, String>> records = new ArrayList<>();
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                KAFKA.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG,
                "it-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class))) {
            consumer.subscribe(List.of(OrganizationTopics.ORGANIZATION_CREATED));
            await().atMost(Duration.ofSeconds(30)).until(() -> {
                consumer.poll(Duration.ofMillis(500)).forEach(records::add);
                return !records.isEmpty();
            });
        }

        ConsumerRecord<String, String> record = records.getFirst();
        assertThat(record.key()).isEqualTo(created.id().toString());
        JsonNode json = jsonMapper.readTree(record.value());
        assertThat(json.get("eventType").asString()).isEqualTo("OrganizationCreated");
        assertThat(json.get("tenantId").asString()).isEqualTo(created.id().toString());
        assertThat(json.get("payload").get("code").asString()).isEqualTo("KAFKA-IT");

        await().atMost(Duration.ofSeconds(10))
                .until(() -> jdbcTemplate.queryForObject(
                                "SELECT count(*) FROM outbox_events WHERE published_at IS NULL", Integer.class)
                        == 0);
    }
}
