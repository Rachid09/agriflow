package ma.agriflow.organization.application.event;

/**
 * Port d'ecriture dans l'outbox transactionnelle (ADR-0020).
 *
 * <p>L'implementation DOIT participer a la transaction courante : un evenement n'existe que si
 * l'ecriture metier qui l'a produit est validee.
 */
public interface EventOutbox {

    void append(OutboxMessage message);
}
