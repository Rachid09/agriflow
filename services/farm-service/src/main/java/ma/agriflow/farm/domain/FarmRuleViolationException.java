package ma.agriflow.farm.domain;

/** Violation d'une regle metier Farm Management (HTTP 422). */
public class FarmRuleViolationException extends RuntimeException {

    public FarmRuleViolationException(String message) {
        super(message);
    }
}
