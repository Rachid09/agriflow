package ma.agriflow.organization.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import ma.agriflow.organization.domain.membership.Membership;
import ma.agriflow.organization.domain.membership.MembershipRepository;
import ma.agriflow.organization.domain.membership.MembershipRole;
import ma.agriflow.organization.domain.membership.MembershipRuleViolationException;
import ma.agriflow.organization.domain.membership.MembershipStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
public class MembershipRepositoryAdapter implements MembershipRepository {

    private static final String UNIQUE_ACTIVE_CONSTRAINT = "uk_memberships_active_user";

    private final MembershipJpaRepository jpa;

    public MembershipRepositoryAdapter(MembershipJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Membership save(Membership membership) {
        try {
            return toDomain(jpa.saveAndFlush(toEntity(membership)));
        } catch (DataIntegrityViolationException exception) {
            String cause = exception.getMostSpecificCause().getMessage();
            if (cause != null && cause.toLowerCase().contains(UNIQUE_ACTIVE_CONSTRAINT)) {
                throw new MembershipRuleViolationException("Vous etes deja membre de cette organisation.");
            }
            throw exception;
        }
    }

    @Override
    public Optional<Membership> findById(UUID id) {
        return jpa.findById(id).map(MembershipRepositoryAdapter::toDomain);
    }

    @Override
    public Optional<Membership> findActive(UUID organizationId, String userId) {
        return jpa.findByOrganizationIdAndUserIdAndStatus(organizationId, userId, MembershipStatus.ACTIVE)
                .map(MembershipRepositoryAdapter::toDomain);
    }

    @Override
    public List<Membership> findByOrganization(UUID organizationId) {
        return jpa.findByOrganizationIdOrderByCreatedAt(organizationId).stream()
                .map(MembershipRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    public List<Membership> findActiveByUser(String userId) {
        return jpa.findByUserIdAndStatusOrderByCreatedAt(userId, MembershipStatus.ACTIVE).stream()
                .map(MembershipRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    public long countActiveWithRole(UUID organizationId, MembershipRole role) {
        return jpa.countActiveWithRole(organizationId, role.name());
    }

    private static MembershipEntity toEntity(Membership m) {
        return new MembershipEntity(
                m.id(),
                m.organizationId(),
                m.userId(),
                m.email(),
                RolesCsv.write(m.roles()),
                m.status(),
                m.createdAt(),
                m.updatedAt());
    }

    private static Membership toDomain(MembershipEntity e) {
        return Membership.restore(
                e.getId(),
                e.getOrganizationId(),
                e.getUserId(),
                e.getEmail(),
                RolesCsv.read(e.getRoles()),
                e.getStatus(),
                e.getCreatedAt(),
                e.getUpdatedAt());
    }
}
