package ma.agriflow.farm.infrastructure.projection;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Depots Spring Data des projections. */
public final class ProjectionRepositories {

    private ProjectionRepositories() {}

    public interface Tenants extends JpaRepository<TenantEntity, UUID> {}

    public interface Members extends JpaRepository<TenantMemberEntity, UUID> {
        List<TenantMemberEntity> findByTenantIdAndUserIdAndActiveTrue(UUID tenantId, String userId);
    }

    public interface ProcessedEvents extends JpaRepository<ProcessedEventEntity, UUID> {}
}
