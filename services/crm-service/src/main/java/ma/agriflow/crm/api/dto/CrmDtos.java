package ma.agriflow.crm.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;
import ma.agriflow.crm.application.CrmUseCases.Conversion;
import ma.agriflow.crm.domain.Customer;
import ma.agriflow.crm.domain.Lead;

/** Contrats HTTP de crm-service. */
public final class CrmDtos {

    private CrmDtos() {}

    public record CreateLeadRequest(
            @NotBlank @Size(max = 150) @Schema(example = "Youssef Amrani") String name,
            @Size(max = 150) @Schema(example = "Agrumes du Souss SARL") String company,
            @Email @Size(max = 254) String email,
            @Size(max = 30) @Schema(example = "+212 6 12 34 56 78") String phone,
            @Size(max = 50) @Schema(example = "Salon SIAM") String source) {}

    public record ConvertLeadRequest(@Size(max = 100) @Schema(example = "Agadir") String city) {}

    public record CreateCustomerRequest(
            @NotBlank @Size(max = 150) String name,
            @Email @Size(max = 254) String email,
            @Size(max = 30) String phone,
            @Size(max = 100) String city) {}

    public record LeadResponse(
            UUID id,
            String name,
            String company,
            String email,
            String phone,
            String source,
            Lead.Status status,
            UUID customerId,
            Instant createdAt) {
        public static LeadResponse from(Lead l) {
            return new LeadResponse(
                    l.id(),
                    l.name(),
                    l.company(),
                    l.email(),
                    l.phone(),
                    l.source(),
                    l.status(),
                    l.customerId(),
                    l.createdAt());
        }
    }

    public record CustomerResponse(
            UUID id, String name, String email, String phone, String city, UUID leadId, Instant createdAt) {
        public static CustomerResponse from(Customer c) {
            return new CustomerResponse(c.id(), c.name(), c.email(), c.phone(), c.city(), c.leadId(), c.createdAt());
        }
    }

    public record ConversionResponse(LeadResponse lead, CustomerResponse customer) {
        public static ConversionResponse from(Conversion c) {
            return new ConversionResponse(LeadResponse.from(c.lead()), CustomerResponse.from(c.customer()));
        }
    }
}
