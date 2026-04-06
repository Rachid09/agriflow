package ma.agriflow.organization.application.membership;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import ma.agriflow.organization.application.event.DomainEventFactory;
import ma.agriflow.organization.application.event.EventOutbox;
import ma.agriflow.organization.application.event.EventTypes;
import ma.agriflow.organization.application.event.EventTypes.MembershipPayload;
import ma.agriflow.organization.application.exception.OrganizationNotFoundException;
import ma.agriflow.organization.application.exception.OrganizationSuspendedException;
import ma.agriflow.organization.application.exception.ResourceNotFoundException;
import ma.agriflow.organization.application.security.CurrentUser;
import ma.agriflow.organization.application.security.OrganizationAccessGuard;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationRepository;
import ma.agriflow.organization.domain.membership.Invitation;
import ma.agriflow.organization.domain.membership.InvitationRepository;
import ma.agriflow.organization.domain.membership.Membership;
import ma.agriflow.organization.domain.membership.MembershipRepository;
import ma.agriflow.organization.domain.membership.MembershipRole;
import ma.agriflow.organization.domain.membership.MembershipRuleViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Invitations : emission, consultation, revocation, acceptation (RG-ORG-03, RG-ORG-05). */
@Service
public class InvitationUseCases {

    private static final Logger log = LoggerFactory.getLogger(InvitationUseCases.class);

    private final OrganizationRepository organizationRepository;
    private final InvitationRepository invitationRepository;
    private final MembershipRepository membershipRepository;
    private final OrganizationAccessGuard guard;
    private final EventOutbox eventOutbox;
    private final DomainEventFactory events;
    private final Clock clock;
    private final Duration validity;

    public InvitationUseCases(
            OrganizationRepository organizationRepository,
            InvitationRepository invitationRepository,
            MembershipRepository membershipRepository,
            OrganizationAccessGuard guard,
            EventOutbox eventOutbox,
            DomainEventFactory events,
            Clock clock,
            @Value("${agriflow.invitations.validity:P7D}") Duration validity) {
        this.organizationRepository = organizationRepository;
        this.invitationRepository = invitationRepository;
        this.membershipRepository = membershipRepository;
        this.guard = guard;
        this.eventOutbox = eventOutbox;
        this.events = events;
        this.clock = clock;
        this.validity = validity;
    }

    /** RG-ORG-05 : administrateur de l'organisation ou administrateur plateforme. */
    @Transactional
    public Invitation.Issued invite(UUID organizationId, String email, Set<MembershipRole> roles) {
        CurrentUser user = guard.requireOrganizationAdmin(organizationId);
        requireActiveOrganization(organizationId);
        Invitation.Issued issued = Invitation.issue(organizationId, email, roles, user.userId(), validity, clock);
        if (invitationRepository.existsPending(
                organizationId, issued.invitation().email())) {
            throw new MembershipRuleViolationException("Une invitation est deja en attente pour cette adresse.");
        }
        invitationRepository.save(issued.invitation());
        log.info(
                "Invitation emise : organisation={}, invitation={}",
                organizationId,
                issued.invitation().id());
        return issued;
    }

    @Transactional(readOnly = true)
    public List<Invitation> list(UUID organizationId) {
        guard.requireOrganizationAdmin(organizationId);
        return invitationRepository.findByOrganization(organizationId);
    }

    @Transactional
    public Invitation revoke(UUID organizationId, UUID invitationId) {
        guard.requireOrganizationAdmin(organizationId);
        Invitation invitation = invitationRepository
                .findById(invitationId)
                .filter(found -> found.organizationId().equals(organizationId))
                .orElseThrow(() -> ResourceNotFoundException.invitation(invitationId));
        invitation.revoke();
        return invitationRepository.save(invitation);
    }

    /**
     * Acceptation par l'utilisateur connecte (RG-ORG-03). Cree l'adhesion et publie
     * {@code MembershipCreated}.
     */
    @Transactional
    public Membership accept(String rawToken) {
        CurrentUser user = guard.currentUser();
        Invitation invitation = invitationRepository
                .findByTokenHash(Invitation.hash(rawToken))
                .orElseThrow(ResourceNotFoundException::invitationToken);
        requireActiveOrganization(invitation.organizationId());
        if (membershipRepository
                .findActive(invitation.organizationId(), user.userId())
                .isPresent()) {
            throw new MembershipRuleViolationException("Vous etes deja membre de cette organisation.");
        }
        Membership membership = invitation.accept(user.userId(), user.email(), clock);
        invitationRepository.save(invitation);
        Membership saved = membershipRepository.save(membership);
        eventOutbox.append(events.create(
                EventTypes.MEMBERSHIP_CREATED,
                EventTypes.V1,
                saved.organizationId(),
                saved.id(),
                new MembershipPayload(saved.id(), saved.organizationId(), saved.userId(), saved.roles())));
        log.info("Adhesion creee : organisation={}, adhesion={}", saved.organizationId(), saved.id());
        return saved;
    }

    private void requireActiveOrganization(UUID organizationId) {
        Organization organization = organizationRepository
                .findById(organizationId)
                .orElseThrow(() -> OrganizationNotFoundException.byId(organizationId));
        if (!organization.isActive()) {
            throw new OrganizationSuspendedException(organizationId);
        }
    }
}
