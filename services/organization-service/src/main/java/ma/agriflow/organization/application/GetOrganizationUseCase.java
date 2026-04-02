package ma.agriflow.organization.application;

import java.util.UUID;
import ma.agriflow.organization.application.exception.OrganizationNotFoundException;
import ma.agriflow.organization.domain.InvalidOrganizationCodeException;
import ma.agriflow.organization.domain.Organization;
import ma.agriflow.organization.domain.OrganizationCode;
import ma.agriflow.organization.domain.OrganizationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consultation d'une organisation, par identifiant ou par code.
 *
 * <p>La consultation reste possible quel que soit le statut : RG-ORG-02 bloque les operations
 * metier d'une organisation suspendue, pas sa lecture.
 *
 * <p>Limitation connue de cette iteration : toute organisation est visible d'un PLATFORM_ADMIN. Le
 * filtrage par adhesion sera introduit avec Membership.
 */
@Service
public class GetOrganizationUseCase {

    private final OrganizationRepository organizationRepository;

    public GetOrganizationUseCase(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    /** {@code readOnly = true} : indique au pilote et a Hibernate qu'aucune ecriture n'aura lieu. */
    @Transactional(readOnly = true)
    public Organization byId(UUID id) {
        return organizationRepository.findById(id).orElseThrow(() -> OrganizationNotFoundException.byId(id));
    }

    /**
     * Recherche par code, apres normalisation.
     *
     * <p>{@code /by-code/atlas} retrouve donc {@code ATLAS}. La normalisation est appliquee sans
     * valider le format : un code inexistant doit produire un 404, pas un 400.
     */
    @Transactional(readOnly = true)
    public Organization byCode(String rawCode) {
        if (rawCode == null) {
            throw OrganizationNotFoundException.byCode("");
        }

        String normalizedCode = OrganizationCode.normalize(rawCode);

        // Un code au format invalide ne peut correspondre a aucune organisation :
        // c'est une absence de resultat (404), non une requete malformee (400).
        OrganizationCode code;
        try {
            code = new OrganizationCode(normalizedCode);
        } catch (InvalidOrganizationCodeException exception) {
            throw OrganizationNotFoundException.byCode(normalizedCode);
        }

        return organizationRepository
                .findByCode(code)
                .orElseThrow(() -> OrganizationNotFoundException.byCode(normalizedCode));
    }
}
