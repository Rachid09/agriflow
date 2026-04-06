package ma.agriflow.organization.domain.membership;

/** Statut d'une adhesion. Une adhesion revoquee ne donne plus aucun droit (RG-ORG-04). */
public enum MembershipStatus {
    ACTIVE,
    REVOKED
}
