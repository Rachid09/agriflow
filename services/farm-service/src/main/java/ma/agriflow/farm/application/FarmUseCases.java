package ma.agriflow.farm.application;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import ma.agriflow.farm.application.event.DomainEventFactory;
import ma.agriflow.farm.application.event.EventOutbox;
import ma.agriflow.farm.application.event.FarmEvents;
import ma.agriflow.farm.application.tenancy.TenantGuard;
import ma.agriflow.farm.domain.CropCycle;
import ma.agriflow.farm.domain.FarmNotFoundException;
import ma.agriflow.farm.domain.FarmRepositories;
import ma.agriflow.farm.domain.FarmRuleViolationException;
import ma.agriflow.farm.domain.Harvest;
import ma.agriflow.farm.domain.Plot;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cas d'utilisation Farm Management.
 *
 * <p>Chaque methode commence par la resolution du tenant : aucune lecture ni ecriture hors du tenant
 * courant (ADR-0001). Les ecritures exigent une organisation active (RG-FARM-05).
 */
@Service
public class FarmUseCases {

    private final FarmRepositories.Plots plots;
    private final FarmRepositories.CropCycles cycles;
    private final FarmRepositories.Harvests harvests;
    private final TenantGuard tenant;
    private final EventOutbox outbox;
    private final DomainEventFactory events;
    private final Clock clock;

    public FarmUseCases(
            FarmRepositories.Plots plots,
            FarmRepositories.CropCycles cycles,
            FarmRepositories.Harvests harvests,
            TenantGuard tenant,
            EventOutbox outbox,
            DomainEventFactory events,
            Clock clock) {
        this.plots = plots;
        this.cycles = cycles;
        this.harvests = harvests;
        this.tenant = tenant;
        this.outbox = outbox;
        this.events = events;
        this.clock = clock;
    }

    // ---------------------------------------------------------------- Parcelles

    @Transactional
    public Plot createPlot(String name, BigDecimal areaHectares, String location) {
        UUID tenantId = tenant.forWrite(TenantGuard.FARM_WRITERS);
        Plot plot = Plot.create(tenantId, name, areaHectares, location, clock);
        if (plots.existsByName(tenantId, plot.name())) {
            throw new FarmRuleViolationException("Une parcelle porte deja ce nom.");
        }
        Plot saved = plots.save(plot);
        outbox.append(events.create(
                FarmEvents.PLOT_CREATED,
                FarmEvents.V1,
                tenantId,
                saved.id(),
                new FarmEvents.PlotCreated(saved.id(), saved.name(), saved.areaHectares())));
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Plot> listPlots() {
        return plots.findAll(tenant.forRead());
    }

    @Transactional(readOnly = true)
    public Plot getPlot(UUID id) {
        UUID tenantId = tenant.forRead();
        return plots.find(tenantId, id).orElseThrow(() -> new FarmNotFoundException("Parcelle", id));
    }

    // ---------------------------------------------------------------- Cycles de culture

    @Transactional
    public CropCycle startCropCycle(UUID plotId, String crop, LocalDate startDate, LocalDate expectedEndDate) {
        UUID tenantId = tenant.forWrite(TenantGuard.FARM_WRITERS);
        plots.find(tenantId, plotId).orElseThrow(() -> new FarmNotFoundException("Parcelle", plotId));
        CropCycle saved = cycles.save(CropCycle.start(tenantId, plotId, crop, startDate, expectedEndDate, clock));
        outbox.append(events.create(
                FarmEvents.CROP_CYCLE_STARTED,
                FarmEvents.V1,
                tenantId,
                saved.id(),
                new FarmEvents.CropCycleStarted(saved.id(), plotId, saved.crop(), saved.startDate())));
        return saved;
    }

    @Transactional
    public CropCycle closeCropCycle(UUID id, LocalDate endDate) {
        UUID tenantId = tenant.forWrite(TenantGuard.FARM_WRITERS);
        CropCycle cycle = cycles.find(tenantId, id).orElseThrow(() -> new FarmNotFoundException("Cycle", id));
        cycle.close(endDate);
        return cycles.save(cycle);
    }

    @Transactional(readOnly = true)
    public List<CropCycle> listCropCycles(UUID plotIdOrNull) {
        return cycles.findAll(tenant.forRead(), plotIdOrNull);
    }

    @Transactional(readOnly = true)
    public CropCycle getCropCycle(UUID id) {
        UUID tenantId = tenant.forRead();
        return cycles.find(tenantId, id).orElseThrow(() -> new FarmNotFoundException("Cycle", id));
    }

    // ---------------------------------------------------------------- Recoltes

    @Transactional
    public Harvest recordHarvest(UUID cropCycleId, LocalDate harvestDate, BigDecimal quantityKg) {
        UUID tenantId = tenant.forWrite(TenantGuard.FARM_WRITERS);
        // RG-FARM-03 : le cycle est cherche DANS le tenant courant.
        CropCycle cycle =
                cycles.find(tenantId, cropCycleId).orElseThrow(() -> new FarmNotFoundException("Cycle", cropCycleId));
        Harvest saved = harvests.save(Harvest.record(cycle, harvestDate, quantityKg, clock));
        outbox.append(events.create(
                FarmEvents.HARVEST_RECORDED,
                FarmEvents.V1,
                tenantId,
                saved.id(),
                new FarmEvents.HarvestRecorded(
                        saved.id(),
                        saved.cropCycleId(),
                        saved.plotId(),
                        saved.crop(),
                        saved.harvestDate(),
                        saved.quantityKg(),
                        saved.availableKg())));
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Harvest> listHarvests(boolean onlyAvailable) {
        return harvests.findAll(tenant.forRead(), onlyAvailable);
    }

    @Transactional(readOnly = true)
    public Harvest getHarvest(UUID id) {
        UUID tenantId = tenant.forRead();
        return harvests.find(tenantId, id).orElseThrow(() -> new FarmNotFoundException("Recolte", id));
    }
}
