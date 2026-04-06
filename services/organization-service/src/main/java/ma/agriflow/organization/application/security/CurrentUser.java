package ma.agriflow.organization.application.security;

import java.util.Objects;

/**
 * Utilisateur authentifie, tel que fourni par le jeton Keycloak.
 *
 * @param userId {@code sub} du jeton
 * @param platformAdmin porte le role technique {@code agriflow-platform-admin}
 */
public record CurrentUser(String userId, String email, boolean platformAdmin) {

    public CurrentUser {
        Objects.requireNonNull(userId, "userId");
    }
}
