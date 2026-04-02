package ma.agriflow.organization.domain;

/**
 * Nom d'organisation ne respectant pas les regles du domaine.
 *
 * <p>Erreur de validation d'entree, traduite en HTTP 400 par la couche API.
 */
public class InvalidOrganizationNameException extends RuntimeException {

    public InvalidOrganizationNameException(String message) {
        super(message);
    }
}
