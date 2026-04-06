package ma.agriflow.organization.domain.membership;

/**
 * Roles metier d'un membre dans une organisation (liste fermee, ADR-0021, Q9).
 *
 * <p>Ce sont des roles METIER, distincts des roles techniques Keycloak.
 */
public enum MembershipRole {
    /** Administre l'organisation : invitations, roles, revocations (RG-ORG-05). */
    ORG_ADMIN,
    /** Gere parcelles, cycles de culture et recoltes. */
    FARM_MANAGER,
    /** Gere prospects, clients et commandes. */
    SALES_MANAGER,
    /** Consultation. */
    MEMBER
}
