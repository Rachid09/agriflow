package ma.agriflow.farm.domain;

import java.util.UUID;

/** Ressource absente DANS le tenant courant (HTTP 404). Une ressource d'un autre tenant est "absente". */
public class FarmNotFoundException extends RuntimeException {

    public FarmNotFoundException(String resource, UUID id) {
        super(resource + " introuvable : " + id + ".");
    }
}
