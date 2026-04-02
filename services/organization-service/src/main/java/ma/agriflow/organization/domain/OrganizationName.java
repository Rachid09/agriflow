package ma.agriflow.organization.domain;

/**
 * Nom lisible d'une organisation.
 *
 * <p>Normalisation : suppression des espaces de bordure uniquement. Les espaces internes sont
 * conserves, un nom tel que {@code "Cooperative du Souss"} devant rester intact.
 *
 * <p>Contrairement au code, le nom est modifiable : un endpoint de mise a jour pourra le changer dans
 * une iteration ulterieure.
 */
public record OrganizationName(String value) {

    public static final int MAX_LENGTH = 200;

    public OrganizationName {
        if (value == null) {
            throw new InvalidOrganizationNameException("Le nom de l'organisation est obligatoire.");
        }

        value = value.trim();

        if (value.isEmpty()) {
            throw new InvalidOrganizationNameException("Le nom de l'organisation ne peut pas etre vide.");
        }

        if (value.length() > MAX_LENGTH) {
            throw new InvalidOrganizationNameException(
                    "Le nom ne peut pas depasser %d caracteres.".formatted(MAX_LENGTH));
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
