package ma.agriflow.organization.application.exception;

import java.util.UUID;

/** Adhesion ou invitation introuvable (HTTP 404). */
public class ResourceNotFoundException extends RuntimeException {

    private ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException membership(UUID id) {
        return new ResourceNotFoundException("Adhesion introuvable : " + id + ".");
    }

    public static ResourceNotFoundException invitation(UUID id) {
        return new ResourceNotFoundException("Invitation introuvable : " + id + ".");
    }

    public static ResourceNotFoundException invitationToken() {
        return new ResourceNotFoundException("Invitation introuvable.");
    }
}
