package ma.agriflow.organization.application.exception;

/**
 * Organisation introuvable, par identifiant ou par code.
 *
 * <p>Traduite en HTTP 404 par la couche API.
 *
 * <p>Le message ne revele pas si la ressource n'existe pas ou n'est pas visible : cette distinction
 * pourra devenir significative lorsque les lectures seront filtrees par adhesion (Membership).
 */
public class OrganizationNotFoundException extends RuntimeException {

    public OrganizationNotFoundException(String message) {
        super(message);
    }

    public static OrganizationNotFoundException byId(Object id) {
        return new OrganizationNotFoundException("Aucune organisation ne correspond a l'identifiant %s.".formatted(id));
    }

    public static OrganizationNotFoundException byCode(String code) {
        return new OrganizationNotFoundException("Aucune organisation ne correspond au code %s.".formatted(code));
    }
}
