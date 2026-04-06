package ma.agriflow.organization.domain.membership;

/** Violation d'une regle metier sur les adhesions ou invitations (HTTP 422). */
public class MembershipRuleViolationException extends RuntimeException {

    public MembershipRuleViolationException(String message) {
        super(message);
    }
}
