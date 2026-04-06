package ma.agriflow.organization.application;

import java.time.Clock;
import java.util.UUID;
import ma.agriflow.organization.application.event.DomainEventFactory;
import ma.agriflow.organization.application.event.EventOutbox;
import ma.agriflow.organization.application.event.EventTypes;
import ma.agriflow.organization.application.event.EventTypes.OrganizationStatusChangedPayload;
import ma.agriflow.organization.application.exception.OrganizationNotFoundException;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Suspension et reactivation d'une organisation (RG-ORG-06, RG-ORG-11).
 *
 * <p>La suspension est propagee aux autres contextes par {@code OrganizationSuspended} (RG-ORG-02).
 * Le role PLATFORM_ADMIN est verifie par la configuration de securite.
 */
@Service
public class ManageOrganizationStatusUseCase {

    private static final Logger log = LoggerFactory.getLogger(ManageOrganizationStatusUseCase.class);

    private final OrganizationRepository organizationRepository;
    private final EventOutbox eventOutbox;
    private final DomainEventFactory events;
    private final Clock clock;

    public ManageOrganizationStatusUseCase(
            OrganizationRepository organizationRepository,
            EventOutbox eventOutbox,
            DomainEventFactory events,
            Clock clock) {
        this.organizationRepository = organizationRepository;
        this.eventOutbox = eventOutbox;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public Organization suspend(UUID organizationId) {
        Organization organization = load(organizationId);
        organization.suspend(clock);
        Organization saved = organizationRepository.save(organization);
        eventOutbox.append(statusEvent(EventTypes.ORGANIZATION_SUSPENDED, saved));
        log.info("Organisation suspendue : id={}", organizationId);
        return saved;
    }

    @Transactional
    public Organization reactivate(UUID organizationId) {
        Organization organization = load(organizationId);
        organization.reactivate(clock);
        Organization saved = organizationRepository.save(organization);
        eventOutbox.append(statusEvent(EventTypes.ORGANIZATION_REACTIVATED, saved));
        log.info("Organisation reactivee : id={}", organizationId);
        return saved;
    }

    private Organization load(UUID organizationId) {
        return organizationRepository
                .findById(organizationId)
                .orElseThrow(() -> OrganizationNotFoundException.byId(organizationId));
    }

    private ma.agriflow.organization.application.event.OutboxMessage statusEvent(
            String type, Organization organization) {
        return events.create(
                type,
                EventTypes.V1,
                organization.id(),
                organization.id(),
                new OrganizationStatusChangedPayload(
                        organization.id(), organization.status().name()));
    }
}
