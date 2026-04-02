package ma.agriflow.organization.domain;

/**
 * Le code demande est deja porte par une autre organisation (RG-ORG-07).
 *
 * <p>Traduite en HTTP 409 par la couche API.
 *
 * <p>Cette exception peut provenir de deux sources : la verification applicative prealable, ou la
 * contrainte d'unicite PostgreSQL en cas d'ecritures concurrentes. Les deux niveaux sont necessaires.
 */
public class OrganizationCodeAlreadyUsedException extends RuntimeException {

    private final transient OrganizationCode code;

    public OrganizationCodeAlreadyUsedException(OrganizationCode code) {
        super("Une organisation utilise deja le code %s.".formatted(code.value()));
        this.code = code;
    }

    public OrganizationCode code() {
        return code;
    }
}
