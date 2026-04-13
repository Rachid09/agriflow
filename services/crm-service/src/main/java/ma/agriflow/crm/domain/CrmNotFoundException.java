package ma.agriflow.crm.domain;

import java.util.UUID;

/** Ressource absente DANS le tenant courant (HTTP 404). */
public class CrmNotFoundException extends RuntimeException {

    public CrmNotFoundException(String resource, UUID id) {
        super(resource + " introuvable : " + id + ".");
    }
}
