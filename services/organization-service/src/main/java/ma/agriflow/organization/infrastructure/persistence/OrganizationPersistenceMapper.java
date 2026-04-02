package ma.agriflow.organization.infrastructure.persistence;

import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationCode;
import ma.agriflow.organization.domain.OrganizationName;

/**
 * Traduction entre le modele de domaine et l'entite de persistance.
 *
 * <p>Ce mapper ne contient AUCUNE regle metier : il transporte des valeurs. Toute logique metier
 * placee ici serait invisible des tests de domaine et contournerait les invariants de l'agregat.
 */
final class OrganizationPersistenceMapper {

    private OrganizationPersistenceMapper() {}

    static OrganizationEntity toEntity(Organization organization) {
        return new OrganizationEntity(
                organization.id(),
                organization.code().value(),
                organization.name().value(),
                organization.status(),
                organization.createdAt(),
                organization.updatedAt());
    }

    /**
     * Reconstitue l'agregat depuis la base.
     *
     * <p>Passe par {@code Organization.restore} et non par la fabrique de creation : les donnees
     * proviennent d'un etat deja valide, les regles de creation ne doivent pas etre rejouees.
     */
    static Organization toDomain(OrganizationEntity entity) {
        return Organization.restore(
                entity.getId(),
                new OrganizationCode(entity.getCode()),
                new OrganizationName(entity.getName()),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
