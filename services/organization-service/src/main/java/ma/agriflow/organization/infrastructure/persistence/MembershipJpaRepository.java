package ma.agriflow.organization.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import ma.agriflow.organization.domain.membership.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MembershipJpaRepository extends JpaRepository<MembershipEntity, UUID> {

    Optional<MembershipEntity> findByOrganizationIdAndUserIdAndStatus(
            UUID organizationId, String userId, MembershipStatus status);

    List<MembershipEntity> findByOrganizationIdOrderByCreatedAt(UUID organizationId);

    List<MembershipEntity> findByUserIdAndStatusOrderByCreatedAt(String userId, MembershipStatus status);

    @Query(
            value = "SELECT count(*) FROM memberships WHERE organization_id = :organizationId "
                    + "AND status = 'ACTIVE' AND (',' || roles || ',') LIKE ('%,' || :role || ',%')",
            nativeQuery = true)
    long countActiveWithRole(@Param("organizationId") UUID organizationId, @Param("role") String role);
}
