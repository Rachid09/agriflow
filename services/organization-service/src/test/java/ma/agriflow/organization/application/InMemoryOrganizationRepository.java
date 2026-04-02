package ma.agriflow.organization.application;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationCode;
import ma.agriflow.organization.domain.OrganizationCodeAlreadyUsedException;
import ma.agriflow.organization.domain.OrganizationRepository;

/**
 * Implementation en memoire du port de persistance, reservee aux tests.
 *
 * <p>Permet de tester les cas d'utilisation sans base de donnees ni Docker : c'est le benefice
 * concret d'avoir defini le repository comme une interface du domaine.
 *
 * <p>Elle reproduit le comportement essentiel de l'adaptateur reel, notamment le rejet d'un code
 * deja utilise au moment de l'ecriture.
 */
class InMemoryOrganizationRepository implements OrganizationRepository {

    private final Map<UUID, Organization> byId = new HashMap<>();
    private final Map<String, UUID> idByCode = new HashMap<>();

    /** Force l'echec de la prochaine ecriture, pour simuler une collision concurrente. */
    private boolean simulateConcurrentCodeConflict;

    @Override
    public Organization save(Organization organization) {
        String code = organization.code().value();

        if (simulateConcurrentCodeConflict) {
            simulateConcurrentCodeConflict = false;
            throw new OrganizationCodeAlreadyUsedException(organization.code());
        }

        UUID existingId = idByCode.get(code);
        if (existingId != null && !existingId.equals(organization.id())) {
            throw new OrganizationCodeAlreadyUsedException(organization.code());
        }

        byId.put(organization.id(), organization);
        idByCode.put(code, organization.id());
        return organization;
    }

    @Override
    public Optional<Organization> findById(UUID id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public Optional<Organization> findByCode(OrganizationCode code) {
        return Optional.ofNullable(idByCode.get(code.value())).map(byId::get);
    }

    @Override
    public boolean existsByCode(OrganizationCode code) {
        return idByCode.containsKey(code.value());
    }

    void simulateConcurrentCodeConflictOnNextSave() {
        this.simulateConcurrentCodeConflict = true;
    }
}
