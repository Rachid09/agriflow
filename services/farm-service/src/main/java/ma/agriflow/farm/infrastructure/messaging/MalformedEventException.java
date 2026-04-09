package ma.agriflow.farm.infrastructure.messaging;

/** Evenement illisible ou incomplet : non rejouable, envoye directement en DLT. */
public class MalformedEventException extends RuntimeException {

    public MalformedEventException(String message, Throwable cause) {
        super(message, cause);
    }
}
