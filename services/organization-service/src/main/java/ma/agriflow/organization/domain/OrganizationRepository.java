package ma.agriflow.organization.domain;

import java.util.Optional;
import java.util.UUID;

/**
 * Port de persistance des organisations.
 *
 * <p>Cette interface appartient au DOMAINE et ne depend ni de JPA ni de Spring : le domaine definit
 * ce dont il a besoin, l'infrastructure fournit l'implementation. Les cas d'utilisation peuvent ainsi
 * etre testes avec une implementation en memoire, sans base de donnees.
 */
public interface OrganizationRepository {

    /**
     * Enregistre une organisation.
     *
     * @throws OrganizationCodeAlreadyUsedException si le code est deja porte par une autre
     *     organisation. L'implementation doit traduire la violation de contrainte d'unicite en cette
     *     exception metier : la verification prealable par lecture ne suffit pas en cas d'ecritures
     *     concurrentes.
     */
    Organization save(Organization organization);

    Optional<Organization> findById(UUID id);

    Optional<Organization> findByCode(OrganizationCode code);

    boolean existsByCode(OrganizationCode code);
}
