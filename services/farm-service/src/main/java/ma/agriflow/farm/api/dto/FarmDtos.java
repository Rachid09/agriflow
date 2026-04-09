package ma.agriflow.farm.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import ma.agriflow.farm.domain.CropCycle;
import ma.agriflow.farm.domain.Harvest;
import ma.agriflow.farm.domain.Plot;

/** Contrats HTTP de farm-service. */
public final class FarmDtos {

    private FarmDtos() {}

    public record CreatePlotRequest(
            @NotBlank @Size(max = 120) @Schema(example = "Parcelle Nord") String name,
            @NotNull
                    @DecimalMin(value = "0", inclusive = false)
                    @Digits(integer = 8, fraction = 4)
                    @Schema(example = "12.5")
                    BigDecimal areaHectares,
            @Size(max = 200) @Schema(example = "Souss-Massa, Taroudant") String location) {}

    public record PlotResponse(UUID id, String name, BigDecimal areaHectares, String location, Instant createdAt) {
        public static PlotResponse from(Plot p) {
            return new PlotResponse(p.id(), p.name(), p.areaHectares(), p.location(), p.createdAt());
        }
    }

    public record StartCropCycleRequest(
            @NotNull UUID plotId,
            @NotBlank @Size(max = 80) @Schema(example = "Olives") String crop,
            @NotNull LocalDate startDate,
            LocalDate expectedEndDate) {}

    public record CloseCropCycleRequest(@NotNull LocalDate endDate) {}

    public record CropCycleResponse(
            UUID id,
            UUID plotId,
            String crop,
            LocalDate startDate,
            LocalDate expectedEndDate,
            LocalDate endDate,
            CropCycle.Status status) {
        public static CropCycleResponse from(CropCycle c) {
            return new CropCycleResponse(
                    c.id(), c.plotId(), c.crop(), c.startDate(), c.expectedEndDate(), c.endDate(), c.status());
        }
    }

    public record RecordHarvestRequest(
            @NotNull UUID cropCycleId,
            @NotNull LocalDate harvestDate,
            @NotNull
                    @DecimalMin(value = "0", inclusive = false)
                    @Digits(integer = 11, fraction = 3)
                    @Schema(example = "2500")
                    BigDecimal quantityKg) {}

    public record HarvestResponse(
            UUID id,
            UUID cropCycleId,
            UUID plotId,
            String crop,
            LocalDate harvestDate,
            BigDecimal quantityKg,
            BigDecimal reservedKg,
            BigDecimal availableKg) {
        public static HarvestResponse from(Harvest h) {
            return new HarvestResponse(
                    h.id(),
                    h.cropCycleId(),
                    h.plotId(),
                    h.crop(),
                    h.harvestDate(),
                    h.quantityKg(),
                    h.reservedKg(),
                    h.availableKg());
        }
    }
}
