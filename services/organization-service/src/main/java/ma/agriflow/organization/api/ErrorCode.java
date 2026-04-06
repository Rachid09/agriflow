package ma.agriflow.organization.api;

/**
 * Codes d'erreur metier stables, exposes dans le champ {@code errorCode} des reponses d'erreur.
 *
 * <p>Ils sont independants du code HTTP : un client peut ainsi distinguer deux causes partageant le
 * meme statut, sans analyser un message destine a un humain.
 *
 * <p>Ces codes font partie du contrat public et ne doivent pas etre renommes sans versionner l'API.
 */
public final class ErrorCode {

    public static final String INVALID_REQUEST = "INVALID_REQUEST";
    public static final String ORGANIZATION_NOT_FOUND = "ORGANIZATION_NOT_FOUND";
    public static final String ORGANIZATION_CODE_ALREADY_USED = "ORGANIZATION_CODE_ALREADY_USED";
    public static final String TECHNICAL_ERROR = "TECHNICAL_ERROR";
    public static final String INVALID_STATUS_TRANSITION = "INVALID_STATUS_TRANSITION";
    public static final String ORGANIZATION_SUSPENDED = "ORGANIZATION_SUSPENDED";
    public static final String ORGANIZATION_ACCESS_DENIED = "ORGANIZATION_ACCESS_DENIED";
    public static final String RESOURCE_NOT_FOUND = "RESOURCE_NOT_FOUND";
    public static final String MEMBERSHIP_RULE_VIOLATION = "MEMBERSHIP_RULE_VIOLATION";

    private ErrorCode() {}
}
