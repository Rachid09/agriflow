package ma.agriflow.farm.domain;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Parcelle agricole d'une organisation. */
public record Plot(UUID id, UUID tenantId, String name, BigDecimal areaHectares, String location, Instant createdAt) {

    public Plot {
        Objects.requireNonNull(id);
        Objects.requireNonNull(tenantId);
        Objects.requireNonNull(createdAt);
        if (name == null || name.isBlank() || name.strip().length() > 120) {
            throw new FarmRuleViolationException("Le nom de la parcelle est obligatoire (120 caracteres maximum).");
        }
        name = name.strip();
        // RG-FARM-01
        if (areaHectares == null || areaHectares.signum() <= 0) {
            throw new FarmRuleViolationException("La surface d'une parcelle doit etre strictement positive.");
        }
        if (areaHectares.scale() > 4) {
            throw new FarmRuleViolationException("La surface accepte au plus 4 decimales.");
        }
        if (location != null) {
            location = location.isBlank() ? null : location.strip();
            if (location != null && location.length() > 200) {
                throw new FarmRuleViolationException("La localisation ne peut pas depasser 200 caracteres.");
            }
        }
    }

    public static Plot create(UUID tenantId, String name, BigDecimal areaHectares, String location, Clock clock) {
        return new Plot(UUID.randomUUID(), tenantId, name, areaHectares, location, Instant.now(clock));
    }
}
