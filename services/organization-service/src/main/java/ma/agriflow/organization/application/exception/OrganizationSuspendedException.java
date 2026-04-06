package ma.agriflow.organization.application.exception;

import java.util.UUID;

/** RG-ORG-02 : aucune operation metier sur une organisation suspendue (HTTP 409). */
public class OrganizationSuspendedException extends RuntimeException {

    public OrganizationSuspendedException(UUID organizationId) {
        super("L'organisation " + organizationId + " est suspendue.");
    }
}
