package ma.agriflow.crm.application;

import java.time.Clock;
import java.util.List;
import java.util.UUID;
import ma.agriflow.crm.application.event.CrmEvents;
import ma.agriflow.crm.application.event.DomainEventFactory;
import ma.agriflow.crm.application.event.EventOutbox;
import ma.agriflow.crm.application.tenancy.TenantGuard;
import ma.agriflow.crm.domain.CrmNotFoundException;
import ma.agriflow.crm.domain.CrmRepositories;
import ma.agriflow.crm.domain.Customer;
import ma.agriflow.crm.domain.Lead;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cas d'utilisation CRM. Ecritures : ORG_ADMIN ou SALES_MANAGER, organisation active (RG-CRM-03). */
@Service
public class CrmUseCases {

    /** Resultat d'une conversion. */
    public record Conversion(Lead lead, Customer customer) {}

    private final CrmRepositories.Leads leads;
    private final CrmRepositories.Customers customers;
    private final TenantGuard tenant;
    private final EventOutbox outbox;
    private final DomainEventFactory events;
    private final Clock clock;

    public CrmUseCases(
            CrmRepositories.Leads leads,
            CrmRepositories.Customers customers,
            TenantGuard tenant,
            EventOutbox outbox,
            DomainEventFactory events,
            Clock clock) {
        this.leads = leads;
        this.customers = customers;
        this.tenant = tenant;
        this.outbox = outbox;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public Lead createLead(String name, String company, String email, String phone, String source) {
        UUID tenantId = tenant.forWrite(TenantGuard.CRM_WRITERS);
        return leads.save(Lead.create(tenantId, name, company, email, phone, source, clock));
    }

    @Transactional
    public Lead qualifyLead(UUID id) {
        UUID tenantId = tenant.forWrite(TenantGuard.CRM_WRITERS);
        Lead lead = loadLead(tenantId, id);
        lead.qualify(clock);
        return leads.save(lead);
    }

    @Transactional
    public Lead markLeadLost(UUID id) {
        UUID tenantId = tenant.forWrite(TenantGuard.CRM_WRITERS);
        Lead lead = loadLead(tenantId, id);
        lead.markLost(clock);
        return leads.save(lead);
    }

    /** RG-CRM-01, RG-CRM-03. Publie LeadConverted puis CustomerCreated. */
    @Transactional
    public Conversion convertLead(UUID id, String city) {
        UUID tenantId = tenant.forWrite(TenantGuard.CRM_WRITERS);
        Lead lead = loadLead(tenantId, id);
        Customer customer = customers.save(lead.convert(city, clock));
        Lead saved = leads.save(lead);
        outbox.append(events.create(
                CrmEvents.LEAD_CONVERTED,
                CrmEvents.V1,
                tenantId,
                saved.id(),
                new CrmEvents.LeadConverted(saved.id(), customer.id(), saved.name())));
        publishCustomerCreated(customer);
        return new Conversion(saved, customer);
    }

    @Transactional(readOnly = true)
    public List<Lead> listLeads(Lead.Status statusOrNull) {
        return leads.findAll(tenant.forRead(), statusOrNull);
    }

    @Transactional(readOnly = true)
    public Lead getLead(UUID id) {
        return loadLead(tenant.forRead(), id);
    }

    @Transactional
    public Customer createCustomer(String name, String email, String phone, String city) {
        UUID tenantId = tenant.forWrite(TenantGuard.CRM_WRITERS);
        Customer customer = customers.save(Customer.create(tenantId, name, email, phone, city, clock));
        publishCustomerCreated(customer);
        return customer;
    }

    @Transactional(readOnly = true)
    public List<Customer> listCustomers() {
        return customers.findAll(tenant.forRead());
    }

    @Transactional(readOnly = true)
    public Customer getCustomer(UUID id) {
        UUID tenantId = tenant.forRead();
        return customers.find(tenantId, id).orElseThrow(() -> new CrmNotFoundException("Client", id));
    }

    private Lead loadLead(UUID tenantId, UUID id) {
        return leads.find(tenantId, id).orElseThrow(() -> new CrmNotFoundException("Prospect", id));
    }

    private void publishCustomerCreated(Customer c) {
        outbox.append(events.create(
                CrmEvents.CUSTOMER_CREATED,
                CrmEvents.V1,
                c.tenantId(),
                c.id(),
                new CrmEvents.CustomerCreated(c.id(), c.name(), c.email(), c.phone(), c.city(), c.leadId())));
    }
}
