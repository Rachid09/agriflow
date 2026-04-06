package ma.agriflow.organization.domain;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Organisation cliente d'AgriFlow : la racine du tenant.
 *
 * <p>L'identifiant de cette entite est le {@code tenantId} utilise dans l'ensemble du systeme. C'est
 * pourquoi elle ne porte aucun champ {@code tenantId} : ce serait une duplication de sa propre
 * identite.
 *
 * <p>Cette classe est le modele de DOMAINE. Elle ne porte aucune annotation de persistance et ne
 * connait ni JPA, ni Spring, ni HTTP : elle exprime uniquement les regles metier. La traduction vers
 * la base de donnees releve de {@code infrastructure.persistence}.
 *
 * <p>Invariants garantis ici :
 *
 * <ul>
 *   <li>l'identifiant est genere par le serveur, jamais fourni par un client ;
 *   <li>le code et le nom sont valides, car representes par des Value Objects ;
 *   <li>le statut initial est toujours {@link OrganizationStatus#ACTIVE} ;
 *   <li>les horodatages sont generes par le serveur, en UTC ;
 *   <li>{@code updatedAt} n'est jamais anterieur a {@code createdAt} ;
 *   <li>le code ne peut jamais changer : aucune operation ne le permet (RG-ORG-09).
 * </ul>
 */
public final class Organization {

    private final UUID id;
    private final OrganizationCode code;
    private OrganizationName name;
    private OrganizationStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    private Organization(
            UUID id,
            OrganizationCode code,
            OrganizationName name,
            OrganizationStatus status,
            Instant createdAt,
            Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "L'identifiant est obligatoire.");
        this.code = Objects.requireNonNull(code, "Le code est obligatoire.");
        this.name = Objects.requireNonNull(name, "Le nom est obligatoire.");
        this.status = Objects.requireNonNull(status, "Le statut est obligatoire.");
        this.createdAt = Objects.requireNonNull(createdAt, "La date de creation est obligatoire.");
        this.updatedAt = Objects.requireNonNull(updatedAt, "La date de modification est obligatoire.");

        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException(
                    "La date de modification ne peut pas etre anterieure a la date de creation.");
        }
    }

    /**
     * Cree une nouvelle organisation.
     *
     * <p>L'identifiant et les horodatages sont generes ici, cote serveur : ils ne figurent pas dans la
     * requete du client. Le statut initial n'est pas parametrable.
     *
     * <p>L'horloge est injectee plutot que d'appeler {@code Instant.now()} directement, ce qui rend les
     * tests deterministes et evite une dependance cachee au temps systeme.
     */
    public static Organization create(OrganizationCode code, OrganizationName name, Clock clock) {
        Objects.requireNonNull(clock, "L'horloge est obligatoire.");
        Instant now = Instant.now(clock);

        return new Organization(UUID.randomUUID(), code, name, OrganizationStatus.INITIAL_STATUS, now, now);
    }

    /**
     * Reconstitue une organisation depuis un etat persiste.
     *
     * <p>Reserve a la couche de persistance : ne pas utiliser pour creer une organisation, la fabrique
     * {@link #create} etant seule garante des regles de creation.
     */
    public static Organization restore(
            UUID id,
            OrganizationCode code,
            OrganizationName name,
            OrganizationStatus status,
            Instant createdAt,
            Instant updatedAt) {
        return new Organization(id, code, name, status, createdAt, updatedAt);
    }

    /** Indique si l'organisation peut effectuer des operations metier (RG-ORG-02). */
    /** RG-ORG-11 : ACTIVE → SUSPENDED uniquement. */
    public void suspend(Clock clock) {
        transitionTo(OrganizationStatus.SUSPENDED, clock);
    }

    /** RG-ORG-11 : SUSPENDED → ACTIVE uniquement. */
    public void reactivate(Clock clock) {
        transitionTo(OrganizationStatus.ACTIVE, clock);
    }

    private void transitionTo(OrganizationStatus target, Clock clock) {
        if (!status.canTransitionTo(target)) {
            throw new InvalidStatusTransitionException(status, target);
        }
        this.status = target;
        this.updatedAt = Instant.now(clock);
    }

    public boolean isActive() {
        return status == OrganizationStatus.ACTIVE;
    }

    public UUID id() {
        return id;
    }

    public OrganizationCode code() {
        return code;
    }

    public OrganizationName name() {
        return name;
    }

    public OrganizationStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    /**
     * Deux organisations sont identiques si elles partagent le meme identifiant.
     *
     * <p>C'est une entite, non un Value Object : son identite ne depend pas de ses attributs, qui
     * peuvent changer au cours de sa vie.
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof Organization organization && id.equals(organization.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Organization[id=%s, code=%s, status=%s]".formatted(id, code, status);
    }
}
