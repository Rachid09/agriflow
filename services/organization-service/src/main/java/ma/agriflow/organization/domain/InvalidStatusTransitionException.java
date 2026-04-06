package ma.agriflow.organization.domain;

/** Transition de statut interdite par RG-ORG-11. */
public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(OrganizationStatus from, OrganizationStatus to) {
        super("Transition de statut interdite : %s -> %s.".formatted(from, to));
    }
}
