package ma.agriflow.farm.application.tenancy;

import java.util.Optional;
import java.util.UUID;

/** Contexte de la requete courante : utilisateur du JWT et tenant demande. */
public interface RequestContext {

    String userId();

    /** Valeur de l'en-tete {@code X-Tenant-Id}. Une demande, jamais une preuve (ADR-0004). */
    Optional<UUID> requestedTenant();
}
