package ma.agriflow.organization.domain.membership;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Port de persistance des adhesions. */
public interface MembershipRepository {

    Membership save(Membership membership);

    Optional<Membership> findById(UUID id);

    Optional<Membership> findActive(UUID organizationId, String userId);

    List<Membership> findByOrganization(UUID organizationId);

    List<Membership> findActiveByUser(String userId);

    long countActiveWithRole(UUID organizationId, MembershipRole role);
}
