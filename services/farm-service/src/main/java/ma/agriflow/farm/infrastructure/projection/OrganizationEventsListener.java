package ma.agriflow.farm.infrastructure.projection;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import ma.agriflow.farm.infrastructure.messaging.MalformedEventException;
import ma.agriflow.farm.technical.CorrelationIdFilter;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Alimente les projections locales a partir des evenements d'organization-service (ADR-0021, ADR-0022).
 *
 * <ul>
 *   <li><b>Idempotence</b> : l'{@code eventId} est enregistre dans la meme transaction que l'effet ;
 *       un doublon est ignore.
 *   <li><b>Ordre</b> : les evenements arrivent par des topics differents ; chaque projection ne retient
 *       que l'evenement le plus recent ({@code occurredAt}).
 *   <li><b>Correlation</b> : le correlation ID de l'evenement est place dans le MDC le temps du
 *       traitement.
 * </ul>
 */
@Component
public class OrganizationEventsListener {

    private static final Logger log = LoggerFactory.getLogger(OrganizationEventsListener.class);

    private final ProjectionRepositories.Tenants tenants;
    private final ProjectionRepositories.Members members;
    private final ProjectionRepositories.ProcessedEvents processedEvents;
    private final JsonMapper jsonMapper;
    private final Clock clock;

    public OrganizationEventsListener(
            ProjectionRepositories.Tenants tenants,
            ProjectionRepositories.Members members,
            ProjectionRepositories.ProcessedEvents processedEvents,
            JsonMapper jsonMapper,
            Clock clock) {
        this.tenants = tenants;
        this.members = members;
        this.processedEvents = processedEvents;
        this.jsonMapper = jsonMapper;
        this.clock = clock;
    }

    @KafkaListener(
            id = "farm-organization-projections",
            topics = {
                "agriflow.organization.organization-created",
                "agriflow.organization.organization-suspended",
                "agriflow.organization.organization-reactivated",
                "agriflow.organization.membership-created",
                "agriflow.organization.membership-roles-changed",
                "agriflow.organization.membership-revoked"
            })
    @Transactional
    public void onEvent(ConsumerRecord<String, String> record) {
        Envelope event = parse(record);
        if (event.correlationId() != null) {
            MDC.put(CorrelationIdFilter.CORRELATION_ID_MDC_KEY, event.correlationId());
        }
        try {
            if (processedEvents.existsById(event.eventId())) {
                log.debug("Evenement deja traite, ignore : {} {}", event.eventType(), event.eventId());
                return;
            }
            apply(event);
            processedEvents.save(new ProcessedEventEntity(event.eventId(), event.eventType(), clock.instant()));
        } finally {
            MDC.remove(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);
        }
    }

    private void apply(Envelope e) {
        JsonNode p = e.payload();
        switch (e.eventType()) {
            case "OrganizationCreated" -> upsertTenant(e.tenantId(), text(p, "status"), e.occurredAt());
            case "OrganizationSuspended", "OrganizationReactivated" ->
                upsertTenant(e.tenantId(), text(p, "status"), e.occurredAt());
            case "MembershipCreated", "MembershipRolesChanged" -> upsertMember(p, rolesCsv(p), true, e.occurredAt());
            case "MembershipRevoked" -> upsertMember(p, null, false, e.occurredAt());
            default -> log.warn("Type d'evenement inattendu ignore : {}", e.eventType());
        }
    }

    private void upsertTenant(UUID tenantId, String status, Instant occurredAt) {
        tenants.findById(tenantId)
                .ifPresentOrElse(
                        tenant -> tenant.apply(status, occurredAt),
                        () -> tenants.save(new TenantEntity(tenantId, status, occurredAt)));
    }

    private void upsertMember(JsonNode p, String roles, boolean active, Instant occurredAt) {
        UUID membershipId = UUID.fromString(text(p, "membershipId"));
        members.findById(membershipId)
                .ifPresentOrElse(
                        member -> member.apply(roles, active, occurredAt),
                        () -> members.save(new TenantMemberEntity(
                                membershipId,
                                UUID.fromString(text(p, "organizationId")),
                                text(p, "userId"),
                                roles == null ? "MEMBER" : roles,
                                active,
                                occurredAt)));
    }

    private static String rolesCsv(JsonNode payload) {
        JsonNode roles = payload.get("roles");
        if (roles == null || !roles.isArray() || roles.isEmpty()) {
            throw new MalformedEventException("roles manquants", null);
        }
        StringBuilder csv = new StringBuilder();
        roles.forEach(role -> csv.append(csv.isEmpty() ? "" : ",").append(role.asString()));
        return csv.toString();
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            throw new MalformedEventException("Champ manquant : " + field, null);
        }
        return value.asString();
    }

    private Envelope parse(ConsumerRecord<String, String> record) {
        try {
            JsonNode json = jsonMapper.readTree(record.value());
            return new Envelope(
                    UUID.fromString(text(json, "eventId")),
                    text(json, "eventType"),
                    UUID.fromString(text(json, "tenantId")),
                    Instant.parse(text(json, "occurredAt")),
                    json.hasNonNull("correlationId") ? json.get("correlationId").asString() : null,
                    json.get("payload"));
        } catch (MalformedEventException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new MalformedEventException("Evenement illisible sur " + record.topic(), exception);
        }
    }

    private record Envelope(
            UUID eventId,
            String eventType,
            UUID tenantId,
            Instant occurredAt,
            String correlationId,
            JsonNode payload) {}
}
