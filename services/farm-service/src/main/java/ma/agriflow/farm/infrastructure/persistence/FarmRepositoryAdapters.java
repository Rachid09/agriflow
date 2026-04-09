package ma.agriflow.farm.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import ma.agriflow.farm.domain.CropCycle;
import ma.agriflow.farm.domain.FarmRepositories;
import ma.agriflow.farm.domain.Harvest;
import ma.agriflow.farm.domain.Plot;
import org.springframework.stereotype.Repository;

/** Adaptateurs JPA des ports Farm. */
public final class FarmRepositoryAdapters {

    private FarmRepositoryAdapters() {}

    @Repository
    public static class Plots implements FarmRepositories.Plots {
        private final FarmJpaRepositories.PlotJpa jpa;

        public Plots(FarmJpaRepositories.PlotJpa jpa) {
            this.jpa = jpa;
        }

        @Override
        public Plot save(Plot plot) {
            return jpa.saveAndFlush(PlotEntity.from(plot)).toDomain();
        }

        @Override
        public Optional<Plot> find(UUID tenantId, UUID id) {
            return jpa.findByTenantIdAndId(tenantId, id).map(PlotEntity::toDomain);
        }

        @Override
        public List<Plot> findAll(UUID tenantId) {
            return jpa.findByTenantIdOrderByName(tenantId).stream()
                    .map(PlotEntity::toDomain)
                    .toList();
        }

        @Override
        public boolean existsByName(UUID tenantId, String name) {
            return jpa.existsByTenantIdAndNameIgnoreCase(tenantId, name);
        }
    }

    @Repository
    public static class CropCycles implements FarmRepositories.CropCycles {
        private final FarmJpaRepositories.CropCycleJpa jpa;

        public CropCycles(FarmJpaRepositories.CropCycleJpa jpa) {
            this.jpa = jpa;
        }

        @Override
        public CropCycle save(CropCycle cycle) {
            return jpa.saveAndFlush(CropCycleEntity.from(cycle)).toDomain();
        }

        @Override
        public Optional<CropCycle> find(UUID tenantId, UUID id) {
            return jpa.findByTenantIdAndId(tenantId, id).map(CropCycleEntity::toDomain);
        }

        @Override
        public List<CropCycle> findAll(UUID tenantId, UUID plotIdOrNull) {
            List<CropCycleEntity> rows = plotIdOrNull == null
                    ? jpa.findByTenantIdOrderByStartDateDesc(tenantId)
                    : jpa.findByTenantIdAndPlotIdOrderByStartDateDesc(tenantId, plotIdOrNull);
            return rows.stream().map(CropCycleEntity::toDomain).toList();
        }
    }

    @Repository
    public static class Harvests implements FarmRepositories.Harvests {
        private final FarmJpaRepositories.HarvestJpa jpa;

        public Harvests(FarmJpaRepositories.HarvestJpa jpa) {
            this.jpa = jpa;
        }

        @Override
        public Harvest save(Harvest harvest) {
            return jpa.saveAndFlush(HarvestEntity.from(harvest)).toDomain();
        }

        @Override
        public Optional<Harvest> find(UUID tenantId, UUID id) {
            return jpa.findByTenantIdAndId(tenantId, id).map(HarvestEntity::toDomain);
        }

        @Override
        public List<Harvest> findAll(UUID tenantId, boolean onlyAvailable) {
            List<HarvestEntity> rows =
                    onlyAvailable ? jpa.findAvailable(tenantId) : jpa.findByTenantIdOrderByHarvestDateDesc(tenantId);
            return rows.stream().map(HarvestEntity::toDomain).toList();
        }
    }
}
