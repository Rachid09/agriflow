package ma.agriflow.farm.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Ports de persistance. Toute lecture est bornee a un tenant (ADR-0001). */
public final class FarmRepositories {

    private FarmRepositories() {}

    public interface Plots {
        Plot save(Plot plot);

        Optional<Plot> find(UUID tenantId, UUID id);

        List<Plot> findAll(UUID tenantId);

        boolean existsByName(UUID tenantId, String name);
    }

    public interface CropCycles {
        CropCycle save(CropCycle cycle);

        Optional<CropCycle> find(UUID tenantId, UUID id);

        List<CropCycle> findAll(UUID tenantId, UUID plotIdOrNull);
    }

    public interface Harvests {
        Harvest save(Harvest harvest);

        Optional<Harvest> find(UUID tenantId, UUID id);

        List<Harvest> findAll(UUID tenantId, boolean onlyAvailable);
    }
}
