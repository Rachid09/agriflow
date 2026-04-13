package ma.agriflow.crm.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Ports de persistance, toujours bornes au tenant (ADR-0001). */
public final class CrmRepositories {

    private CrmRepositories() {}

    public interface Leads {
        Lead save(Lead lead);

        Optional<Lead> find(UUID tenantId, UUID id);

        List<Lead> findAll(UUID tenantId, Lead.Status statusOrNull);
    }

    public interface Customers {
        Customer save(Customer customer);

        Optional<Customer> find(UUID tenantId, UUID id);

        List<Customer> findAll(UUID tenantId);
    }
}
