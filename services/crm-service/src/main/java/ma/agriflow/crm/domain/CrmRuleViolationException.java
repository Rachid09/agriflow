package ma.agriflow.crm.domain;

/** Violation d'une regle metier CRM (HTTP 422). */
public class CrmRuleViolationException extends RuntimeException {

    public CrmRuleViolationException(String message) {
        super(message);
    }
}
