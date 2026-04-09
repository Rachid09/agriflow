package ma.agriflow.farm.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Depots Spring Data : toutes les methodes prennent le tenant en premier parametre. */
public final class FarmJpaRepositories {

    private FarmJpaRepositories() {}

    public interface PlotJpa extends JpaRepository<PlotEntity, UUID> {
        Optional<PlotEntity> findByTenantIdAndId(UUID tenantId, UUID id);

        List<PlotEntity> findByTenantIdOrderByName(UUID tenantId);

        boolean existsByTenantIdAndNameIgnoreCase(UUID tenantId, String name);
    }

    public interface CropCycleJpa extends JpaRepository<CropCycleEntity, UUID> {
        Optional<CropCycleEntity> findByTenantIdAndId(UUID tenantId, UUID id);

        List<CropCycleEntity> findByTenantIdOrderByStartDateDesc(UUID tenantId);

        List<CropCycleEntity> findByTenantIdAndPlotIdOrderByStartDateDesc(UUID tenantId, UUID plotId);
    }

    public interface HarvestJpa extends JpaRepository<HarvestEntity, UUID> {
        Optional<HarvestEntity> findByTenantIdAndId(UUID tenantId, UUID id);

        List<HarvestEntity> findByTenantIdOrderByHarvestDateDesc(UUID tenantId);

        @Query("SELECT h FROM HarvestEntity h WHERE h.tenantId = :tenantId AND h.reservedKg < h.quantityKg "
                + "ORDER BY h.harvestDate DESC")
        List<HarvestEntity> findAvailable(@Param("tenantId") UUID tenantId);
    }
}
