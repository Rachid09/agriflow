package ma.agriflow.farm.infrastructure.projection;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import ma.agriflow.farm.application.tenancy.TenantAccessPort;
import org.springframework.stereotype.Component;

@Component
public class ProjectionTenantAccess implements TenantAccessPort {

    private final ProjectionRepositories.Tenants tenants;
    private final ProjectionRepositories.Members members;

    public ProjectionTenantAccess(ProjectionRepositories.Tenants tenants, ProjectionRepositories.Members members) {
        this.tenants = tenants;
        this.members = members;
    }

    @Override
    public Optional<String> tenantStatus(UUID tenantId) {
        return tenants.findById(tenantId).map(TenantEntity::getStatus);
    }

    @Override
    public Optional<Set<String>> activeRoles(UUID tenantId, String userId) {
        return members.findByTenantIdAndUserIdAndActiveTrue(tenantId, userId).stream()
                .findFirst()
                .map(member -> Arrays.stream(member.getRoles().split(",")).collect(Collectors.toSet()));
    }
}
