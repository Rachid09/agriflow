package ma.agriflow.organization.domain.membership;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Port de persistance des invitations. */
public interface InvitationRepository {

    Invitation save(Invitation invitation);

    Optional<Invitation> findById(UUID id);

    Optional<Invitation> findByTokenHash(String tokenHash);

    List<Invitation> findByOrganization(UUID organizationId);

    boolean existsPending(UUID organizationId, String email);
}
