package ma.agriflow.organization.domain.membership;

/** Cycle de vie d'une invitation : acceptee une seule fois (RG-ORG-03). */
public enum InvitationStatus {
    PENDING,
    ACCEPTED,
    REVOKED
}
