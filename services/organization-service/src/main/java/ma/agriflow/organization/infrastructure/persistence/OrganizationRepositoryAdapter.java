package ma.agriflow.organization.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationCode;
import ma.agriflow.organization.domain.OrganizationCodeAlreadyUsedException;
import ma.agriflow.organization.domain.OrganizationRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

/**
 * Implementation PostgreSQL du port {@link OrganizationRepository}.
 *
 * <p>Role d'adaptateur : il traduit le vocabulaire du domaine en operations JPA, et inversement. Le
 * domaine ignore totalement l'existence de cette classe.
 */
@Repository
public class OrganizationRepositoryAdapter implements OrganizationRepository {

    /**
     * Nom de la contrainte d'unicite definie dans la migration V1.
     *
     * <p>Sert a distinguer une collision de code d'une autre violation d'integrite : traduire toute
     * {@code DataIntegrityViolationException} en conflit de code masquerait des defauts reels.
     */
    private static final String UNIQUE_CODE_CONSTRAINT = "uk_organizations_code";

    private final OrganizationJpaRepository jpaRepository;

    public OrganizationRepositoryAdapter(OrganizationJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    /**
     * Enregistre l'organisation et traduit une collision de code en exception metier.
     *
     * <p>{@code saveAndFlush} force l'ecriture immediate plutot que de la differer a la fin de la
     * transaction : la violation de contrainte survient ainsi dans ce bloc {@code try}, ou elle peut
     * etre traduite. Avec un simple {@code save}, l'erreur surviendrait au commit, hors de portee.
     *
     * <p>C'est le second niveau de protection de l'unicite (RG-ORG-07) : il couvre le cas de deux
     * creations concurrentes que la verification prealable du cas d'utilisation laisse passer.
     */
    @Override
    public Organization save(Organization organization) {
        try {
            OrganizationEntity saved = jpaRepository.saveAndFlush(OrganizationPersistenceMapper.toEntity(organization));
            return OrganizationPersistenceMapper.toDomain(saved);
        } catch (DataIntegrityViolationException exception) {
            if (isCodeUniquenessViolation(exception)) {
                throw new OrganizationCodeAlreadyUsedException(organization.code());
            }
            // Toute autre violation est inattendue : la relayer telle quelle plutot
            // que de la masquer derriere une erreur metier trompeuse.
            throw exception;
        }
    }

    @Override
    public Optional<Organization> findById(UUID id) {
        return jpaRepository.findById(id).map(OrganizationPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Organization> findByCode(OrganizationCode code) {
        return jpaRepository.findByCode(code.value()).map(OrganizationPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByCode(OrganizationCode code) {
        return jpaRepository.existsByCode(code.value());
    }

    private boolean isCodeUniquenessViolation(DataIntegrityViolationException exception) {
        String description = exception.getMostSpecificCause().getMessage();
        return description != null && description.toLowerCase().contains(UNIQUE_CODE_CONSTRAINT);
    }
}
