package ma.agriflow.organization.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import ma.agriflow.organization.application.event.OrganizationCreatedPayload;
import ma.agriflow.organization.application.event.OutboxMessage;
import ma.agriflow.organization.domain.InvalidOrganizationCodeException;
import ma.agriflow.organization.domain.InvalidOrganizationNameException;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationCode;
import ma.agriflow.organization.domain.OrganizationCodeAlreadyUsedException;
import ma.agriflow.organization.domain.OrganizationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests du cas d'utilisation de creation, sans base ni Kafka. */
class CreateOrganizationUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-09-17T09:15:30Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    private InMemoryOrganizationRepository repository;
    private RecordingEventOutbox outbox;
    private CreateOrganizationUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryOrganizationRepository();
        outbox = new RecordingEventOutbox();
        useCase = new CreateOrganizationUseCase(repository, outbox, () -> Optional.of("corr-123"), FIXED_CLOCK);
    }

    @Test
    @DisplayName("Une organisation valide est creee active, avec un code normalise")
    void createsActiveOrganization() {
        Organization created = useCase.handle(new CreateOrganizationCommand("coop-atlas", "Cooperative Atlas"));

        assertThat(created.code().value()).isEqualTo("COOP-ATLAS");
        assertThat(created.name().value()).isEqualTo("Cooperative Atlas");
        assertThat(created.status()).isEqualTo(OrganizationStatus.ACTIVE);
        assertThat(created.createdAt()).isEqualTo(NOW);
        assertThat(repository.findByCode(new OrganizationCode("COOP-ATLAS"))).contains(created);
    }

    @Test
    @DisplayName("La creation ajoute exactement un evenement OrganizationCreated a l'outbox")
    void appendsOrganizationCreatedEvent() {
        Organization created = useCase.handle(new CreateOrganizationCommand("ATLAS", "Atlas"));

        assertThat(outbox.messages()).hasSize(1);
        OutboxMessage event = outbox.messages().getFirst();
        assertThat(event.eventType()).isEqualTo("OrganizationCreated");
        assertThat(event.schemaVersion()).isEqualTo(1);
        assertThat(event.tenantId()).isEqualTo(created.id());
        assertThat(event.key()).isEqualTo(created.id().toString());
        assertThat(event.occurredAt()).isEqualTo(NOW);
        assertThat(event.correlationId()).isEqualTo("corr-123");
        assertThat(event.payload()).isEqualTo(new OrganizationCreatedPayload(created.id(), "ATLAS", "Atlas", "ACTIVE"));
    }

    @Test
    @DisplayName("Sans correlation ID courant, l'evenement est cree sans correlation ID")
    void eventWithoutCorrelationId() {
        useCase = new CreateOrganizationUseCase(repository, outbox, Optional::empty, FIXED_CLOCK);

        useCase.handle(new CreateOrganizationCommand("ATLAS", "Atlas"));

        assertThat(outbox.messages().getFirst().correlationId()).isNull();
    }

    @Test
    @DisplayName("Un code deja utilise est refuse, et aucun evenement n'est emis")
    void rejectsDuplicateCode() {
        useCase.handle(new CreateOrganizationCommand("ATLAS", "Atlas"));

        assertThatThrownBy(() -> useCase.handle(new CreateOrganizationCommand("atlas", "Autre")))
                .isInstanceOf(OrganizationCodeAlreadyUsedException.class);
        assertThat(outbox.messages()).hasSize(1);
    }

    @Test
    @DisplayName("Une collision concurrente detectee a l'ecriture n'emet aucun evenement")
    void concurrentConflictEmitsNoEvent() {
        repository.simulateConcurrentCodeConflictOnNextSave();

        assertThatThrownBy(() -> useCase.handle(new CreateOrganizationCommand("ATLAS", "Atlas")))
                .isInstanceOf(OrganizationCodeAlreadyUsedException.class);
        assertThat(outbox.messages()).isEmpty();
    }

    @Test
    @DisplayName("Un code invalide est refuse avant toute ecriture")
    void rejectsInvalidCode() {
        assertThatThrownBy(() -> useCase.handle(new CreateOrganizationCommand("!!", "Atlas")))
                .isInstanceOf(InvalidOrganizationCodeException.class);
        assertThat(outbox.messages()).isEmpty();
    }

    @Test
    @DisplayName("Un nom vide est refuse avant toute ecriture")
    void rejectsBlankName() {
        assertThatThrownBy(() -> useCase.handle(new CreateOrganizationCommand("ATLAS", "   ")))
                .isInstanceOf(InvalidOrganizationNameException.class);
        assertThat(outbox.messages()).isEmpty();
    }
}
