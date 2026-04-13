package ma.agriflow.crm.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import ma.agriflow.crm.api.dto.CrmDtos.ConversionResponse;
import ma.agriflow.crm.api.dto.CrmDtos.ConvertLeadRequest;
import ma.agriflow.crm.api.dto.CrmDtos.CreateCustomerRequest;
import ma.agriflow.crm.api.dto.CrmDtos.CreateLeadRequest;
import ma.agriflow.crm.api.dto.CrmDtos.CustomerResponse;
import ma.agriflow.crm.api.dto.CrmDtos.LeadResponse;
import ma.agriflow.crm.application.CrmUseCases;
import ma.agriflow.crm.domain.Lead;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Prospects et clients. En-tete {@code X-Tenant-Id} obligatoire (ADR-0022). */
@RestController
@Tag(name = "CRM", description = "Prospects, conversion, clients")
@SecurityRequirement(name = "bearer-jwt")
public class CrmController {

    private final CrmUseCases crm;

    public CrmController(CrmUseCases crm) {
        this.crm = crm;
    }

    @PostMapping("/api/v1/leads")
    @Operation(summary = "Creer un prospect (ORG_ADMIN, SALES_MANAGER)")
    public ResponseEntity<LeadResponse> createLead(@Valid @RequestBody CreateLeadRequest r) {
        LeadResponse lead = LeadResponse.from(crm.createLead(r.name(), r.company(), r.email(), r.phone(), r.source()));
        return ResponseEntity.created(URI.create("/api/v1/leads/" + lead.id())).body(lead);
    }

    @GetMapping("/api/v1/leads")
    @Operation(summary = "Lister les prospects, eventuellement par statut")
    public List<LeadResponse> listLeads(@RequestParam(required = false) Lead.Status status) {
        return crm.listLeads(status).stream().map(LeadResponse::from).toList();
    }

    @GetMapping("/api/v1/leads/{id}")
    @Operation(summary = "Consulter un prospect")
    public LeadResponse getLead(@PathVariable UUID id) {
        return LeadResponse.from(crm.getLead(id));
    }

    @PostMapping("/api/v1/leads/{id}/qualify")
    @Operation(summary = "Qualifier un prospect")
    public LeadResponse qualify(@PathVariable UUID id) {
        return LeadResponse.from(crm.qualifyLead(id));
    }

    @PostMapping("/api/v1/leads/{id}/lose")
    @Operation(summary = "Marquer un prospect comme perdu")
    public LeadResponse lose(@PathVariable UUID id) {
        return LeadResponse.from(crm.markLeadLost(id));
    }

    @PostMapping("/api/v1/leads/{id}/convert")
    @Operation(summary = "Convertir un prospect en client (RG-CRM-01). Publie LeadConverted et CustomerCreated.")
    public ConversionResponse convert(
            @PathVariable UUID id, @Valid @RequestBody(required = false) ConvertLeadRequest r) {
        return ConversionResponse.from(crm.convertLead(id, r == null ? null : r.city()));
    }

    @PostMapping("/api/v1/customers")
    @Operation(summary = "Creer un client directement (Q12). Publie CustomerCreated.")
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CreateCustomerRequest r) {
        CustomerResponse customer = CustomerResponse.from(crm.createCustomer(r.name(), r.email(), r.phone(), r.city()));
        return ResponseEntity.created(URI.create("/api/v1/customers/" + customer.id()))
                .body(customer);
    }

    @GetMapping("/api/v1/customers")
    @Operation(summary = "Lister les clients")
    public List<CustomerResponse> listCustomers() {
        return crm.listCustomers().stream().map(CustomerResponse::from).toList();
    }

    @GetMapping("/api/v1/customers/{id}")
    @Operation(summary = "Consulter un client")
    public CustomerResponse getCustomer(@PathVariable UUID id) {
        return CustomerResponse.from(crm.getCustomer(id));
    }
}
