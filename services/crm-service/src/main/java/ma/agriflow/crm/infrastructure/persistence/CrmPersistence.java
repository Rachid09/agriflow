package ma.agriflow.crm.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import ma.agriflow.crm.domain.CrmRepositories;
import ma.agriflow.crm.domain.Customer;
import ma.agriflow.crm.domain.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Depots Spring Data et adaptateurs des ports CRM. Toutes les requetes portent le tenant. */
public final class CrmPersistence {

    private CrmPersistence() {}

    public interface LeadJpa extends JpaRepository<LeadEntity, UUID> {
        Optional<LeadEntity> findByTenantIdAndId(UUID tenantId, UUID id);

        List<LeadEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

        List<LeadEntity> findByTenantIdAndStatusOrderByCreatedAtDesc(UUID tenantId, Lead.Status status);
    }

    public interface CustomerJpa extends JpaRepository<CustomerEntity, UUID> {
        Optional<CustomerEntity> findByTenantIdAndId(UUID tenantId, UUID id);

        List<CustomerEntity> findByTenantIdOrderByName(UUID tenantId);
    }

    @Repository
    public static class Leads implements CrmRepositories.Leads {
        private final LeadJpa jpa;

        public Leads(LeadJpa jpa) {
            this.jpa = jpa;
        }

        @Override
        public Lead save(Lead lead) {
            return jpa.saveAndFlush(LeadEntity.from(lead)).toDomain();
        }

        @Override
        public Optional<Lead> find(UUID tenantId, UUID id) {
            return jpa.findByTenantIdAndId(tenantId, id).map(LeadEntity::toDomain);
        }

        @Override
        public List<Lead> findAll(UUID tenantId, Lead.Status statusOrNull) {
            List<LeadEntity> rows = statusOrNull == null
                    ? jpa.findByTenantIdOrderByCreatedAtDesc(tenantId)
                    : jpa.findByTenantIdAndStatusOrderByCreatedAtDesc(tenantId, statusOrNull);
            return rows.stream().map(LeadEntity::toDomain).toList();
        }
    }

    @Repository
    public static class Customers implements CrmRepositories.Customers {
        private final CustomerJpa jpa;

        public Customers(CustomerJpa jpa) {
            this.jpa = jpa;
        }

        @Override
        public Customer save(Customer customer) {
            return jpa.saveAndFlush(CustomerEntity.from(customer)).toDomain();
        }

        @Override
        public Optional<Customer> find(UUID tenantId, UUID id) {
            return jpa.findByTenantIdAndId(tenantId, id).map(CustomerEntity::toDomain);
        }

        @Override
        public List<Customer> findAll(UUID tenantId) {
            return jpa.findByTenantIdOrderByName(tenantId).stream()
                    .map(CustomerEntity::toDomain)
                    .toList();
        }
    }
}
