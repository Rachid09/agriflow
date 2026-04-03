package ma.agriflow.organization.infrastructure.messaging;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OutboxEventJpaRepository extends JpaRepository<OutboxEventEntity, UUID> {

    /**
     * Lot d'evenements en attente, dans l'ordre de creation.
     *
     * <p>{@code FOR UPDATE SKIP LOCKED} : deux instances du service ne publient jamais le meme
     * evenement en parallele (ADR-0020).
     */
    @Query(
            value = "SELECT * FROM outbox_events WHERE published_at IS NULL ORDER BY created_at "
                    + "LIMIT :batchSize FOR UPDATE SKIP LOCKED",
            nativeQuery = true)
    List<OutboxEventEntity> lockPendingBatch(@Param("batchSize") int batchSize);

    @Modifying
    @Query("DELETE FROM OutboxEventEntity e WHERE e.publishedAt IS NOT NULL AND e.publishedAt < :threshold")
    int deletePublishedBefore(@Param("threshold") Instant threshold);
}
