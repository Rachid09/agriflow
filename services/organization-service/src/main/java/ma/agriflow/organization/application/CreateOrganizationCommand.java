package ma.agriflow.organization.application;

/**
 * Donnees necessaires a la creation d'une organisation.
 *
 * <p>Objet de la couche application, distinct du DTO d'API : le cas d'utilisation ne depend ainsi
 * d'aucun detail de transport HTTP et reste testable sans Spring.
 *
 * <p>Ne contient ni identifiant ni horodatage : ces valeurs sont generees par le domaine, jamais
 * fournies par l'appelant.
 */
public record CreateOrganizationCommand(String code, String name) {}
