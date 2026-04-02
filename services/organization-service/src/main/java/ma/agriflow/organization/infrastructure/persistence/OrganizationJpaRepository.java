package ma.agriflow.organization.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository Spring Data sur l'entite de persistance.
 *
 * <p>Interface technique interne au paquet : les couches superieures passent par le port
 * {@link ma.agriflow.organization.domain.OrganizationRepository}, jamais par celle-ci. Spring genere
 * l'implementation a partir du nom des methodes.
 */
interface OrganizationJpaRepository extends JpaRepository<OrganizationEntity, UUID> {

    Optional<OrganizationEntity> findByCode(String code);

    boolean existsByCode(String code);
}
