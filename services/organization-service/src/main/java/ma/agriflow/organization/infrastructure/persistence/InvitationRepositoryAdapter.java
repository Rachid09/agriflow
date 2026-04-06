package ma.agriflow.organization.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import ma.agriflow.organization.domain.membership.Invitation;
import ma.agriflow.organization.domain.membership.InvitationRepository;
import ma.agriflow.organization.domain.membership.InvitationStatus;
import org.springframework.stereotype.Repository;

@Repository
public class InvitationRepositoryAdapter implements InvitationRepository {

    private final InvitationJpaRepository jpa;

    public InvitationRepositoryAdapter(InvitationJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Invitation save(Invitation invitation) {
        return toDomain(jpa.saveAndFlush(toEntity(invitation)));
    }

    @Override
    public Optional<Invitation> findById(UUID id) {
        return jpa.findById(id).map(InvitationRepositoryAdapter::toDomain);
    }

    @Override
    public Optional<Invitation> findByTokenHash(String tokenHash) {
        return jpa.findByTokenHash(tokenHash).map(InvitationRepositoryAdapter::toDomain);
    }

    @Override
    public List<Invitation> findByOrganization(UUID organizationId) {
        return jpa.findByOrganizationIdOrderByCreatedAtDesc(organizationId).stream()
                .map(InvitationRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    public boolean existsPending(UUID organizationId, String email) {
        return jpa.existsByOrganizationIdAndEmailAndStatus(organizationId, email, InvitationStatus.PENDING);
    }

    private static InvitationEntity toEntity(Invitation i) {
        return new InvitationEntity(
                i.id(),
                i.organizationId(),
                i.email(),
                RolesCsv.write(i.roles()),
                i.tokenHash(),
                i.status(),
                i.invitedBy(),
                i.createdAt(),
                i.expiresAt(),
                i.acceptedAt());
    }

    private static Invitation toDomain(InvitationEntity e) {
        return Invitation.restore(
                e.getId(),
                e.getOrganizationId(),
                e.getEmail(),
                RolesCsv.read(e.getRoles()),
                e.getTokenHash(),
                e.getStatus(),
                e.getInvitedBy(),
                e.getCreatedAt(),
                e.getExpiresAt(),
                e.getAcceptedAt());
    }
}
