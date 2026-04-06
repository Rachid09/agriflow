package ma.agriflow.organization.application.membership;

import java.time.Clock;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import ma.agriflow.organization.application.event.DomainEventFactory;
import ma.agriflow.organization.application.event.EventOutbox;
import ma.agriflow.organization.application.event.EventTypes;
import ma.agriflow.organization.application.event.EventTypes.MembershipPayload;
import ma.agriflow.organization.application.event.EventTypes.MembershipRevokedPayload;
import ma.agriflow.organization.application.exception.ResourceNotFoundException;
import ma.agriflow.organization.application.security.OrganizationAccessGuard;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationRepository;
import ma.agriflow.organization.domain.membership.Membership;
import ma.agriflow.organization.domain.membership.MembershipRepository;
import ma.agriflow.organization.domain.membership.MembershipRole;
import ma.agriflow.organization.domain.membership.MembershipRuleViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Consultation et gestion des adhesions (RG-ORG-01, RG-ORG-04, RG-ORG-05). */
@Service
public class MembershipUseCases {

    /** Adhesion de l'utilisateur courant, avec les informations utiles au selecteur d'organisation. */
    public record MyMembership(Membership membership, Organization organization) {}

    private final MembershipRepository membershipRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationAccessGuard guard;
    private final EventOutbox eventOutbox;
    private final DomainEventFactory events;
    private final Clock clock;

    public MembershipUseCases(
            MembershipRepository membershipRepository,
            OrganizationRepository organizationRepository,
            OrganizationAccessGuard guard,
            EventOutbox eventOutbox,
            DomainEventFactory events,
            Clock clock) {
        this.membershipRepository = membershipRepository;
        this.organizationRepository = organizationRepository;
        this.guard = guard;
        this.eventOutbox = eventOutbox;
        this.events = events;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Membership> listForOrganization(UUID organizationId) {
        guard.requireMember(organizationId);
        return membershipRepository.findByOrganization(organizationId);
    }

    /** Organisations de l'utilisateur connecte (RG-ORG-01). */
    @Transactional(readOnly = true)
    public List<MyMembership> mine() {
        String userId = guard.currentUserId();
        return membershipRepository.findActiveByUser(userId).stream()
                .flatMap(membership -> organizationRepository
                        .findById(membership.organizationId())
                        .map(organization -> new MyMembership(membership, organization))
                        .stream())
                .toList();
    }

    @Transactional
    public Membership changeRoles(UUID organizationId, UUID membershipId, Set<MembershipRole> roles) {
        guard.requireOrganizationAdmin(organizationId);
        Membership membership = load(organizationId, membershipId);
        if (membership.hasRole(MembershipRole.ORG_ADMIN) && !roles.contains(MembershipRole.ORG_ADMIN)) {
            requireAnotherAdmin(organizationId);
        }
        membership.changeRoles(roles, clock);
        Membership saved = membershipRepository.save(membership);
        eventOutbox.append(events.create(
                EventTypes.MEMBERSHIP_ROLES_CHANGED,
                EventTypes.V1,
                organizationId,
                saved.id(),
                new MembershipPayload(saved.id(), organizationId, saved.userId(), saved.roles())));
        return saved;
    }

    /** RG-ORG-04 : l'adhesion revoquee ne donne plus aucun droit, ici comme dans les autres services. */
    @Transactional
    public Membership revoke(UUID organizationId, UUID membershipId) {
        guard.requireOrganizationAdmin(organizationId);
        Membership membership = load(organizationId, membershipId);
        if (membership.hasRole(MembershipRole.ORG_ADMIN)) {
            requireAnotherAdmin(organizationId);
        }
        membership.revoke(clock);
        Membership saved = membershipRepository.save(membership);
        eventOutbox.append(events.create(
                EventTypes.MEMBERSHIP_REVOKED,
                EventTypes.V1,
                organizationId,
                saved.id(),
                new MembershipRevokedPayload(saved.id(), organizationId, saved.userId())));
        return saved;
    }

    private Membership load(UUID organizationId, UUID membershipId) {
        return membershipRepository
                .findById(membershipId)
                .filter(found -> found.organizationId().equals(organizationId))
                .orElseThrow(() -> ResourceNotFoundException.membership(membershipId));
    }

    /** RG-ORG-12 : une organisation garde toujours au moins un administrateur actif. */
    private void requireAnotherAdmin(UUID organizationId) {
        if (membershipRepository.countActiveWithRole(organizationId, MembershipRole.ORG_ADMIN) <= 1) {
            throw new MembershipRuleViolationException(
                    "L'organisation doit conserver au moins un administrateur actif.");
        }
    }
}
