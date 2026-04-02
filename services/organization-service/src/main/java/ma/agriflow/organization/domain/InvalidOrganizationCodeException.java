package ma.agriflow.organization.domain;

/**
 * Code d'organisation ne respectant pas les regles du domaine (RG-ORG-08).
 *
 * <p>Erreur de validation d'entree, traduite en HTTP 400 par la couche API.
 */
public class InvalidOrganizationCodeException extends RuntimeException {

    public InvalidOrganizationCodeException(String message) {
        super(message);
    }
}
