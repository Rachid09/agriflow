package ma.agriflow.organization.application.security;

/** Port d'acces a l'utilisateur courant (implemente a partir du SecurityContext). */
@FunctionalInterface
public interface CurrentUserProvider {

    CurrentUser current();
}
