package ma.agriflow.organization.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import ma.agriflow.organization.domain.OrganizationStatus;

/**
 * Representation persistante d'une organisation.
 *
 * <p>Classe distincte du modele de domaine {@link ma.agriflow.organization.domain.Organization} :
 * JPA impose un constructeur sans argument et des champs modifiables, contraintes techniques qui ne
 * doivent pas dicter la forme du modele metier. La traduction entre les deux est assuree par
 * {@link OrganizationPersistenceMapper}.
 *
 * <p>Cette classe ne contient aucune regle metier : elle ne fait que transporter des donnees vers et
 * depuis la base.
 *
 * <p>Le schema est gere exclusivement par Flyway ({@code ddl-auto: validate}) : les annotations
 * decrivent la table existante, elles ne la creent pas.
 */
@Entity
@Table(name = "organizations")
public class OrganizationEntity {

    /** Identifiant du tenant. Genere par le domaine, jamais par la base. */
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /** Immuable apres creation (RG-ORG-09) : {@code updatable = false} l'impose au niveau JPA. */
    @Column(name = "code", nullable = false, updatable = false, length = 32)
    private String code;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OrganizationStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Requis par JPA. Ne pas utiliser directement. */
    protected OrganizationEntity() {}

    OrganizationEntity(
            UUID id, String code, String name, OrganizationStatus status, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    UUID getId() {
        return id;
    }

    String getCode() {
        return code;
    }

    String getName() {
        return name;
    }

    OrganizationStatus getStatus() {
        return status;
    }

    Instant getCreatedAt() {
        return createdAt;
    }

    Instant getUpdatedAt() {
        return updatedAt;
    }
}
