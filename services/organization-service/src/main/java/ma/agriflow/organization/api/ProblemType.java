package ma.agriflow.organization.api;

import java.net.URI;

/**
 * Types de probleme exposes dans les reponses d'erreur (RFC 7807).
 *
 * <p>Le schema {@code urn:} est retenu plutot qu'une URL {@code https://} : une URL laisse attendre
 * un document consultable, ce qui imposerait de controler et d'heberger un domaine. Une URN est un
 * identifiant stable qui n'engage aucune ressource en ligne.
 *
 * <p>Ces identifiants font partie du contrat public : un client peut s'y fier pour reagir a une
 * erreur precise. Ils ne doivent pas changer sans versionner l'API.
 */
public final class ProblemType {

    private static final String PREFIX = "urn:agriflow:problem:";

    public static final URI INVALID_REQUEST = URI.create(PREFIX + "invalid-request");
    public static final URI ORGANIZATION_NOT_FOUND = URI.create(PREFIX + "organization-not-found");
    public static final URI ORGANIZATION_CODE_ALREADY_USED = URI.create(PREFIX + "organization-code-already-used");
    public static final URI TECHNICAL_ERROR = URI.create(PREFIX + "technical-error");
    public static final URI INVALID_STATUS_TRANSITION = URI.create(PREFIX + "invalid-status-transition");
    public static final URI ORGANIZATION_SUSPENDED = URI.create(PREFIX + "organization-suspended");
    public static final URI ORGANIZATION_ACCESS_DENIED = URI.create(PREFIX + "organization-access-denied");
    public static final URI RESOURCE_NOT_FOUND = URI.create(PREFIX + "resource-not-found");
    public static final URI MEMBERSHIP_RULE_VIOLATION = URI.create(PREFIX + "membership-rule-violation");

    private ProblemType() {}
}
