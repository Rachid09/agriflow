package ma.agriflow.organization.domain;

import java.util.Set;

/**
 * Etat operationnel d'une organisation (RG-ORG-10, RG-ORG-11).
 *
 * <pre>
 *   ACTIVE  &lt;-&gt;  SUSPENDED
 * </pre>
 *
 * <p>{@code TRIAL} ne figure volontairement pas ici : il relevera du futur domaine Subscription.
 * Melanger un etat commercial d'abonnement avec l'etat operationnel du tenant rendrait indissociables
 * deux notions qui evoluent independamment.
 *
 * <p>{@code ARCHIVED}, {@code DELETED} et {@code PENDING} sont egalement exclus : aucune regle
 * documentee ne les definit, et la suppression physique n'est pas prevue.
 */
public enum OrganizationStatus {

    /** Organisation operationnelle : toutes les operations metier sont permises. */
    ACTIVE,

    /**
     * Organisation suspendue : les operations metier sont bloquees dans tous les bounded contexts
     * (RG-ORG-02). La consultation reste possible.
     */
    SUSPENDED;

    /** Statut attribue a toute organisation nouvellement creee (RG-ORG-10). */
    public static final OrganizationStatus INITIAL_STATUS = ACTIVE;

    /**
     * Indique si la transition vers {@code target} est autorisee.
     *
     * <p>Aucun endpoint ne declenche de transition dans cette iteration. La regle est neanmoins portee
     * par le domaine des maintenant, afin que la suspension future ne puisse pas etre implementee en
     * contournant ces contraintes.
     */
    public boolean canTransitionTo(OrganizationStatus target) {
        return allowedTransitions().contains(target);
    }

    public Set<OrganizationStatus> allowedTransitions() {
        return switch (this) {
            case ACTIVE -> Set.of(SUSPENDED);
            case SUSPENDED -> Set.of(ACTIVE);
        };
    }
}
