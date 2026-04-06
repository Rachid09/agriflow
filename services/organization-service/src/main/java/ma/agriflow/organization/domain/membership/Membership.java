package ma.agriflow.organization.domain.membership;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Adhesion d'un utilisateur Keycloak a une organisation (RG-ORG-01).
 *
 * <p>{@code userId} est le {@code sub} du jeton Keycloak : AgriFlow ne copie pas le modele utilisateur.
 */
public final class Membership {

    private final UUID id;
    private final UUID organizationId;
    private final String userId;
    private final String email;
    private Set<MembershipRole> roles;
    private MembershipStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    private Membership(
            UUID id,
            UUID organizationId,
            String userId,
            String email,
            Set<MembershipRole> roles,
            MembershipStatus status,
            Instant createdAt,
            Instant updatedAt) {
        this.id = Objects.requireNonNull(id);
        this.organizationId = Objects.requireNonNull(organizationId);
        this.userId = Objects.requireNonNull(userId);
        this.email = MembershipRules.normalizeEmail(email);
        this.roles = MembershipRules.requireRoles(roles);
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public static Membership create(
            UUID organizationId, String userId, String email, Set<MembershipRole> roles, Clock clock) {
        Instant now = Instant.now(clock);
        return new Membership(
                UUID.randomUUID(), organizationId, userId, email, roles, MembershipStatus.ACTIVE, now, now);
    }

    public static Membership restore(
            UUID id,
            UUID organizationId,
            String userId,
            String email,
            Set<MembershipRole> roles,
            MembershipStatus status,
            Instant createdAt,
            Instant updatedAt) {
        return new Membership(id, organizationId, userId, email, roles, status, createdAt, updatedAt);
    }

    public void changeRoles(Set<MembershipRole> newRoles, Clock clock) {
        requireActive();
        this.roles = MembershipRules.requireRoles(newRoles);
        this.updatedAt = Instant.now(clock);
    }

    /** RG-ORG-04 : definitif. Une nouvelle invitation est necessaire pour revenir. */
    public void revoke(Clock clock) {
        requireActive();
        this.status = MembershipStatus.REVOKED;
        this.updatedAt = Instant.now(clock);
    }

    private void requireActive() {
        if (status != MembershipStatus.ACTIVE) {
            throw new MembershipRuleViolationException("L'adhesion est revoquee.");
        }
    }

    public boolean isActive() {
        return status == MembershipStatus.ACTIVE;
    }

    public boolean hasRole(MembershipRole role) {
        return isActive() && roles.contains(role);
    }

    public UUID id() {
        return id;
    }

    public UUID organizationId() {
        return organizationId;
    }

    public String userId() {
        return userId;
    }

    public String email() {
        return email;
    }

    public Set<MembershipRole> roles() {
        return roles;
    }

    public MembershipStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
