package ma.agriflow.farm.application.event;

import java.util.Optional;

/** Fournit le correlation ID de la requete en cours, s'il existe. */
@FunctionalInterface
public interface CorrelationIdProvider {

    Optional<String> current();
}
