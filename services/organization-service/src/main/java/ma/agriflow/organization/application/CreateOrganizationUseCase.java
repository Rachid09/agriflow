package ma.agriflow.organization.application;

import java.time.Clock;
import java.util.UUID;
import ma.agriflow.organization.application.event.CorrelationIdProvider;
import ma.agriflow.organization.application.event.EventOutbox;
import ma.agriflow.organization.application.event.OrganizationCreatedPayload;
import ma.agriflow.organization.application.event.OutboxMessage;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationCode;
import ma.agriflow.organization.domain.OrganizationCodeAlreadyUsedException;
import ma.agriflow.organization.domain.OrganizationName;
import ma.agriflow.organization.domain.OrganizationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creation d'une organisation (RG-ORG-06, RG-ORG-07, RG-ORG-10).
 *
 * <p>Le controle du role PLATFORM_ADMIN n'est pas effectue ici : il releve de la configuration de
 * securite, appliquee avant que la requete n'atteigne cette classe.
 */
@Service
public class CreateOrganizationUseCase {

    private static final Logger log = LoggerFactory.getLogger(CreateOrganizationUseCase.class);

    private final OrganizationRepository organizationRepository;
    private final EventOutbox eventOutbox;
    private final CorrelationIdProvider correlationIdProvider;
    private final Clock clock;

    public CreateOrganizationUseCase(
            OrganizationRepository organizationRepository,
            EventOutbox eventOutbox,
            CorrelationIdProvider correlationIdProvider,
            Clock clock) {
        this.organizationRepository = organizationRepository;
        this.eventOutbox = eventOutbox;
        this.correlationIdProvider = correlationIdProvider;
        this.clock = clock;
    }

    /**
     * Cree et enregistre une organisation.
     *
     * <p>L'unicite du code est verifiee a deux niveaux (RG-ORG-07) :
     *
     * <ol>
     *   <li>ici, pour produire une erreur metier explicite dans le cas courant ;
     *   <li>dans l'adaptateur de persistance, via la contrainte {@code UNIQUE} de PostgreSQL, qui
     *       tranche le cas de deux creations concurrentes.
     * </ol>
     *
     * <p>La verification prealable seule serait insuffisante : entre la lecture et l'ecriture, une
     * autre transaction peut inserer le meme code.
     *
     * <p>{@code @Transactional} delimite l'unite de travail : la verification et l'ecriture
     * appartiennent a la meme transaction, validee a la sortie de la methode ou annulee si une
     * exception s'echappe.
     */
    @Transactional
    public Organization handle(CreateOrganizationCommand command) {
        OrganizationCode code = new OrganizationCode(command.code());
        OrganizationName name = new OrganizationName(command.name());

        if (organizationRepository.existsByCode(code)) {
            throw new OrganizationCodeAlreadyUsedException(code);
        }

        Organization organization = Organization.create(code, name, clock);
        Organization saved = organizationRepository.save(organization);

        // Meme transaction que l'ecriture metier (ADR-0020) : si la transaction
        // est annulee, l'evenement disparait avec elle.
        eventOutbox.append(organizationCreated(saved));

        log.info("Organisation creee : id={}, code={}", saved.id(), saved.code().value());
        return saved;
    }

    /** L'organisation creee est sa propre racine de tenant : tenantId = organizationId. */
    private OutboxMessage organizationCreated(Organization organization) {
        return new OutboxMessage(
                UUID.randomUUID(),
                OrganizationCreatedPayload.EVENT_TYPE,
                OrganizationCreatedPayload.SCHEMA_VERSION,
                organization.id(),
                clock.instant(),
                correlationIdProvider.current().orElse(null),
                organization.id().toString(),
                OrganizationCreatedPayload.from(organization));
    }
}
