package ma.agriflow.farm.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import ma.agriflow.farm.api.dto.FarmDtos.CloseCropCycleRequest;
import ma.agriflow.farm.api.dto.FarmDtos.CreatePlotRequest;
import ma.agriflow.farm.api.dto.FarmDtos.CropCycleResponse;
import ma.agriflow.farm.api.dto.FarmDtos.HarvestResponse;
import ma.agriflow.farm.api.dto.FarmDtos.PlotResponse;
import ma.agriflow.farm.api.dto.FarmDtos.RecordHarvestRequest;
import ma.agriflow.farm.api.dto.FarmDtos.StartCropCycleRequest;
import ma.agriflow.farm.application.FarmUseCases;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Parcelles, cycles de culture et recoltes.
 *
 * <p>Chaque requete porte {@code X-Tenant-Id} : l'organisation choisie par l'utilisateur, verifiee
 * contre ses adhesions (ADR-0022).
 */
@RestController
@Tag(name = "Farm", description = "Parcelles, cycles de culture, recoltes")
@SecurityRequirement(name = "bearer-jwt")
public class FarmController {

    private final FarmUseCases farm;

    public FarmController(FarmUseCases farm) {
        this.farm = farm;
    }

    @PostMapping("/api/v1/plots")
    @Operation(summary = "Creer une parcelle (ORG_ADMIN, FARM_MANAGER). Publie PlotCreated.")
    public ResponseEntity<PlotResponse> createPlot(@Valid @RequestBody CreatePlotRequest request) {
        PlotResponse plot =
                PlotResponse.from(farm.createPlot(request.name(), request.areaHectares(), request.location()));
        return ResponseEntity.created(URI.create("/api/v1/plots/" + plot.id())).body(plot);
    }

    @GetMapping("/api/v1/plots")
    @Operation(summary = "Lister les parcelles")
    public List<PlotResponse> listPlots() {
        return farm.listPlots().stream().map(PlotResponse::from).toList();
    }

    @GetMapping("/api/v1/plots/{id}")
    @Operation(summary = "Consulter une parcelle")
    public PlotResponse getPlot(@PathVariable UUID id) {
        return PlotResponse.from(farm.getPlot(id));
    }

    @PostMapping("/api/v1/crop-cycles")
    @Operation(summary = "Demarrer un cycle de culture. Publie CropCycleStarted.")
    public ResponseEntity<CropCycleResponse> startCropCycle(@Valid @RequestBody StartCropCycleRequest request) {
        CropCycleResponse cycle = CropCycleResponse.from(
                farm.startCropCycle(request.plotId(), request.crop(), request.startDate(), request.expectedEndDate()));
        return ResponseEntity.created(URI.create("/api/v1/crop-cycles/" + cycle.id()))
                .body(cycle);
    }

    @PostMapping("/api/v1/crop-cycles/{id}/close")
    @Operation(summary = "Clore un cycle de culture")
    public CropCycleResponse closeCropCycle(@PathVariable UUID id, @Valid @RequestBody CloseCropCycleRequest request) {
        return CropCycleResponse.from(farm.closeCropCycle(id, request.endDate()));
    }

    @GetMapping("/api/v1/crop-cycles")
    @Operation(summary = "Lister les cycles de culture, eventuellement d'une parcelle")
    public List<CropCycleResponse> listCropCycles(@RequestParam(required = false) UUID plotId) {
        return farm.listCropCycles(plotId).stream().map(CropCycleResponse::from).toList();
    }

    @GetMapping("/api/v1/crop-cycles/{id}")
    @Operation(summary = "Consulter un cycle de culture")
    public CropCycleResponse getCropCycle(@PathVariable UUID id) {
        return CropCycleResponse.from(farm.getCropCycle(id));
    }

    @PostMapping("/api/v1/harvests")
    @Operation(summary = "Enregistrer une recolte (RG-FARM-02, RG-FARM-03). Publie HarvestRecorded.")
    public ResponseEntity<HarvestResponse> recordHarvest(@Valid @RequestBody RecordHarvestRequest request) {
        HarvestResponse harvest = HarvestResponse.from(
                farm.recordHarvest(request.cropCycleId(), request.harvestDate(), request.quantityKg()));
        return ResponseEntity.created(URI.create("/api/v1/harvests/" + harvest.id()))
                .body(harvest);
    }

    @GetMapping("/api/v1/harvests")
    @Operation(summary = "Lister les recoltes ; available=true pour celles ayant du disponible")
    public List<HarvestResponse> listHarvests(@RequestParam(defaultValue = "false") boolean available) {
        return farm.listHarvests(available).stream().map(HarvestResponse::from).toList();
    }

    @GetMapping("/api/v1/harvests/{id}")
    @Operation(summary = "Consulter une recolte")
    public HarvestResponse getHarvest(@PathVariable UUID id) {
        return HarvestResponse.from(farm.getHarvest(id));
    }
}
