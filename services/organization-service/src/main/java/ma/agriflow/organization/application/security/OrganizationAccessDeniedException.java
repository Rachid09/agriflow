package ma.agriflow.organization.application.security;

import java.util.UUID;

/** L'utilisateur n'a pas d'adhesion active, ou pas le role requis, dans l'organisation (HTTP 403). */
public class OrganizationAccessDeniedException extends RuntimeException {

    public OrganizationAccessDeniedException(UUID organizationId) {
        super("Acces refuse a l'organisation " + organizationId + ".");
    }
}
