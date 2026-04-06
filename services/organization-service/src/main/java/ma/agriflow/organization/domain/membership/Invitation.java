package ma.agriflow.organization.domain.membership;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Invitation d'une adresse e-mail a rejoindre une organisation (RG-ORG-03, RG-ORG-05).
 *
 * <p>Le jeton n'est jamais stocke en clair : seule son empreinte SHA-256 est conservee. Le jeton brut
 * n'est connu qu'au moment de l'emission.
 */
public final class Invitation {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UUID id;
    private final UUID organizationId;
    private final String email;
    private final Set<MembershipRole> roles;
    private final String tokenHash;
    private InvitationStatus status;
    private final String invitedBy;
    private final Instant createdAt;
    private final Instant expiresAt;
    private Instant acceptedAt;

    private Invitation(
            UUID id,
            UUID organizationId,
            String email,
            Set<MembershipRole> roles,
            String tokenHash,
            InvitationStatus status,
            String invitedBy,
            Instant createdAt,
            Instant expiresAt,
            Instant acceptedAt) {
        this.id = Objects.requireNonNull(id);
        this.organizationId = Objects.requireNonNull(organizationId);
        this.email = MembershipRules.normalizeEmail(email);
        this.roles = MembershipRules.requireRoles(roles);
        this.tokenHash = Objects.requireNonNull(tokenHash);
        this.status = Objects.requireNonNull(status);
        this.invitedBy = Objects.requireNonNull(invitedBy);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.expiresAt = Objects.requireNonNull(expiresAt);
        this.acceptedAt = acceptedAt;
    }

    /** Invitation emise et son jeton brut, a transmettre une seule fois a l'invite. */
    public record Issued(Invitation invitation, String rawToken) {}

    public static Issued issue(
            UUID organizationId,
            String email,
            Set<MembershipRole> roles,
            String invitedBy,
            Duration validity,
            Clock clock) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant now = Instant.now(clock);
        Invitation invitation = new Invitation(
                UUID.randomUUID(),
                organizationId,
                email,
                roles,
                hash(rawToken),
                InvitationStatus.PENDING,
                invitedBy,
                now,
                now.plus(validity),
                null);
        return new Issued(invitation, rawToken);
    }

    public static Invitation restore(
            UUID id,
            UUID organizationId,
            String email,
            Set<MembershipRole> roles,
            String tokenHash,
            InvitationStatus status,
            String invitedBy,
            Instant createdAt,
            Instant expiresAt,
            Instant acceptedAt) {
        return new Invitation(
                id, organizationId, email, roles, tokenHash, status, invitedBy, createdAt, expiresAt, acceptedAt);
    }

    public static String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 indisponible", exception);
        }
    }

    /**
     * Accepte l'invitation (RG-ORG-03) et cree l'adhesion correspondante.
     *
     * @param userEmail e-mail du jeton de l'utilisateur : il doit correspondre a l'invitation
     */
    public Membership accept(String userId, String userEmail, Clock clock) {
        if (status != InvitationStatus.PENDING) {
            throw new MembershipRuleViolationException("Cette invitation n'est plus valable.");
        }
        Instant now = Instant.now(clock);
        if (!now.isBefore(expiresAt)) {
            throw new MembershipRuleViolationException("Cette invitation a expire.");
        }
        if (userEmail == null || !email.equals(MembershipRules.normalizeEmail(userEmail))) {
            throw new MembershipRuleViolationException("Cette invitation est destinee a une autre adresse e-mail.");
        }
        this.status = InvitationStatus.ACCEPTED;
        this.acceptedAt = now;
        return Membership.create(organizationId, userId, email, roles, clock);
    }

    public void revoke() {
        if (status != InvitationStatus.PENDING) {
            throw new MembershipRuleViolationException("Seule une invitation en attente peut etre revoquee.");
        }
        this.status = InvitationStatus.REVOKED;
    }

    public boolean isExpired(Clock clock) {
        return !Instant.now(clock).isBefore(expiresAt);
    }

    public UUID id() {
        return id;
    }

    public UUID organizationId() {
        return organizationId;
    }

    public String email() {
        return email;
    }

    public Set<MembershipRole> roles() {
        return roles;
    }

    public String tokenHash() {
        return tokenHash;
    }

    public InvitationStatus status() {
        return status;
    }

    public String invitedBy() {
        return invitedBy;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public Instant acceptedAt() {
        return acceptedAt;
    }
}
