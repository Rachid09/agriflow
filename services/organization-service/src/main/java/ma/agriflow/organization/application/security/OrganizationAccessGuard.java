package ma.agriflow.organization.application.security;

import java.util.UUID;
import ma.agriflow.organization.domain.membership.MembershipRepository;
import ma.agriflow.organization.domain.membership.MembershipRole;
import org.springframework.stereotype.Component;

/**
 * Controle d'acces metier a une organisation (ADR-0004, RG-ORG-04, RG-ORG-05).
 *
 * <p>Un identifiant d'organisation dans l'URL ne prouve rien : l'acces exige une adhesion ACTIVE de
 * l'utilisateur courant. L'administrateur plateforme passe outre, pour l'amorcage et le support.
 */
@Component
public class OrganizationAccessGuard {

    private final CurrentUserProvider currentUserProvider;
    private final MembershipRepository membershipRepository;

    public OrganizationAccessGuard(CurrentUserProvider currentUserProvider, MembershipRepository membershipRepository) {
        this.currentUserProvider = currentUserProvider;
        this.membershipRepository = membershipRepository;
    }

    /** Exige une adhesion active (tout role) ou le role plateforme. */
    public CurrentUser requireMember(UUID organizationId) {
        CurrentUser user = currentUserProvider.current();
        if (user.platformAdmin()) {
            return user;
        }
        membershipRepository
                .findActive(organizationId, user.userId())
                .orElseThrow(() -> new OrganizationAccessDeniedException(organizationId));
        return user;
    }

    /** Exige le role ORG_ADMIN dans l'organisation, ou le role plateforme (RG-ORG-05). */
    public CurrentUser requireOrganizationAdmin(UUID organizationId) {
        CurrentUser user = currentUserProvider.current();
        if (user.platformAdmin()) {
            return user;
        }
        boolean admin = membershipRepository
                .findActive(organizationId, user.userId())
                .map(membership -> membership.hasRole(MembershipRole.ORG_ADMIN))
                .orElse(false);
        if (!admin) {
            throw new OrganizationAccessDeniedException(organizationId);
        }
        return user;
    }

    public CurrentUser currentUser() {
        return currentUserProvider.current();
    }

    /** Pour les journaux d'audit : sujet de l'utilisateur courant. */
    public String currentUserId() {
        return currentUserProvider.current().userId();
    }
}
