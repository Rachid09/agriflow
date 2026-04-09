package ma.agriflow.farm.domain;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** Cycle de culture sur une parcelle. */
public final class CropCycle {

    public enum Status {
        ACTIVE,
        CLOSED
    }

    private final UUID id;
    private final UUID tenantId;
    private final UUID plotId;
    private final String crop;
    private final LocalDate startDate;
    private final LocalDate expectedEndDate;
    private LocalDate endDate;
    private Status status;
    private final Instant createdAt;

    private CropCycle(
            UUID id,
            UUID tenantId,
            UUID plotId,
            String crop,
            LocalDate startDate,
            LocalDate expectedEndDate,
            LocalDate endDate,
            Status status,
            Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.tenantId = Objects.requireNonNull(tenantId);
        this.plotId = Objects.requireNonNull(plotId);
        if (crop == null || crop.isBlank() || crop.strip().length() > 80) {
            throw new FarmRuleViolationException("La culture est obligatoire (80 caracteres maximum).");
        }
        this.crop = crop.strip();
        this.startDate = Objects.requireNonNull(startDate, "La date de debut est obligatoire.");
        if (expectedEndDate != null && expectedEndDate.isBefore(startDate)) {
            throw new FarmRuleViolationException("La date de fin prevue precede la date de debut.");
        }
        this.expectedEndDate = expectedEndDate;
        this.endDate = endDate;
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public static CropCycle start(
            UUID tenantId, UUID plotId, String crop, LocalDate startDate, LocalDate expectedEndDate, Clock clock) {
        return new CropCycle(
                UUID.randomUUID(),
                tenantId,
                plotId,
                crop,
                startDate,
                expectedEndDate,
                null,
                Status.ACTIVE,
                Instant.now(clock));
    }

    public static CropCycle restore(
            UUID id,
            UUID tenantId,
            UUID plotId,
            String crop,
            LocalDate startDate,
            LocalDate expectedEndDate,
            LocalDate endDate,
            Status status,
            Instant createdAt) {
        return new CropCycle(id, tenantId, plotId, crop, startDate, expectedEndDate, endDate, status, createdAt);
    }

    public void close(LocalDate end) {
        if (status != Status.ACTIVE) {
            throw new FarmRuleViolationException("Le cycle de culture est deja clos.");
        }
        if (end == null || end.isBefore(startDate)) {
            throw new FarmRuleViolationException("La date de fin doit suivre la date de debut.");
        }
        this.endDate = end;
        this.status = Status.CLOSED;
    }

    /** RG-FARM-02 : une recolte ne precede pas le debut du cycle. */
    public void requireHarvestDate(LocalDate harvestDate) {
        if (harvestDate == null || harvestDate.isBefore(startDate)) {
            throw new FarmRuleViolationException(
                    "La date de recolte ne peut pas preceder le debut du cycle (" + startDate + ").");
        }
        if (endDate != null && harvestDate.isAfter(endDate)) {
            throw new FarmRuleViolationException("La date de recolte suit la fin du cycle (" + endDate + ").");
        }
    }

    public UUID id() {
        return id;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public UUID plotId() {
        return plotId;
    }

    public String crop() {
        return crop;
    }

    public LocalDate startDate() {
        return startDate;
    }

    public LocalDate expectedEndDate() {
        return expectedEndDate;
    }

    public LocalDate endDate() {
        return endDate;
    }

    public Status status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
