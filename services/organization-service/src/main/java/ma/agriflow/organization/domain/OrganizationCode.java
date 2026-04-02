package ma.agriflow.organization.domain;

import java.util.regex.Pattern;

/**
 * Code metier d'une organisation (RG-ORG-07 a RG-ORG-09).
 *
 * <p>Value Object : deux codes de meme valeur normalisee sont egaux, et un code invalide ne peut pas
 * exister. Normalisation et validation sont appliquees a la construction, ce qui rend impossible la
 * circulation d'un code incorrect dans le reste du domaine.
 *
 * <p>Normalisation : suppression des espaces de bordure, puis passage en majuscules.
 *
 * <p>Immuabilite (RG-ORG-09) : un {@code record} n'expose aucun mutateur, et {@link Organization} ne
 * fournit aucune operation de changement de code.
 */
public record OrganizationCode(String value) {

    public static final int MIN_LENGTH = 2;
    public static final int MAX_LENGTH = 32;

    /**
     * Segments alphanumeriques majuscules separes par des tirets simples.
     *
     * <p>Cette expression interdit structurellement le tiret en debut et en fin ainsi que les tirets
     * consecutifs : il n'est pas necessaire de les verifier separement.
     */
    private static final Pattern EXPECTED_FORMAT = Pattern.compile("^[A-Z0-9]+(?:-[A-Z0-9]+)*$");

    public OrganizationCode {
        if (value == null) {
            throw new InvalidOrganizationCodeException("Le code de l'organisation est obligatoire.");
        }

        value = normalize(value);

        // La longueur est verifiee avant le format afin de produire un message
        // distinct et precis pour chacune des deux regles.
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new InvalidOrganizationCodeException(
                    "Le code doit contenir entre %d et %d caracteres.".formatted(MIN_LENGTH, MAX_LENGTH));
        }

        if (!EXPECTED_FORMAT.matcher(value).matches()) {
            throw new InvalidOrganizationCodeException(
                    "Le code ne peut contenir que des lettres majuscules, des chiffres et des tirets "
                            + "simples entre segments (exemples : ATLAS, FARM-001, COOP-CASA-12).");
        }
    }

    /**
     * Normalise une valeur brute sans la valider.
     *
     * <p>Utilise pour la recherche par code : {@code /by-code/atlas} doit retrouver {@code ATLAS}.
     */
    public static String normalize(String rawValue) {
        return rawValue.trim().toUpperCase();
    }

    @Override
    public String toString() {
        return value;
    }
}
