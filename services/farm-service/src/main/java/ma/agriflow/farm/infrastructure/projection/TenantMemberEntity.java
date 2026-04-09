package ma.agriflow.farm.infrastructure.projection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Projection locale d'une adhesion (ADR-0021). */
@Entity
@Table(name = "tenant_members")
public class TenantMemberEntity {

    @Id
    @Column(name = "membership_id")
    private UUID membershipId;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "user_id", nullable = false, length = 64)
    private String userId;

    @Column(nullable = false, length = 200)
    private String roles;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "last_event_at", nullable = false)
    private Instant lastEventAt;

    protected TenantMemberEntity() {}

    public TenantMemberEntity(
            UUID membershipId, UUID tenantId, String userId, String roles, boolean active, Instant lastEventAt) {
        this.membershipId = membershipId;
        this.tenantId = tenantId;
        this.userId = userId;
        this.roles = roles;
        this.active = active;
        this.lastEventAt = lastEventAt;
    }

    /**
     * Applique un evenement plus recent que le dernier applique.
     *
     * <p>Une adhesion revoquee le reste : un {@code MembershipCreated} rejoue en retard ne la reactive pas.
     */
    public boolean apply(String newRoles, boolean newActive, Instant occurredAt) {
        if (!occurredAt.isAfter(lastEventAt) || (!active && newActive)) {
            return false;
        }
        if (newRoles != null) {
            this.roles = newRoles;
        }
        this.active = newActive;
        this.lastEventAt = occurredAt;
        return true;
    }

    public String getRoles() {
        return roles;
    }

    public boolean isActive() {
        return active;
    }
}
