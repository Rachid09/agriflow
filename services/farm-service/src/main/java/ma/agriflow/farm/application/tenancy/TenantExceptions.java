package ma.agriflow.farm.application.tenancy;

import java.util.UUID;

/** Erreurs de resolution du tenant. */
public final class TenantExceptions {

    private TenantExceptions() {}

    /** HTTP 400 : aucune organisation selectionnee. */
    public static class TenantNotSelected extends RuntimeException {
        public TenantNotSelected() {
            super("L'en-tete X-Tenant-Id est obligatoire.");
        }
    }

    /** HTTP 403 : pas d'adhesion active, ou role insuffisant. */
    public static class TenantAccessDenied extends RuntimeException {
        public TenantAccessDenied(UUID tenantId) {
            super("Acces refuse a l'organisation " + tenantId + ".");
        }
    }

    /** HTTP 409 : RG-ORG-02, RG-FARM-05. */
    public static class TenantSuspended extends RuntimeException {
        public TenantSuspended(UUID tenantId) {
            super("L'organisation " + tenantId + " est suspendue.");
        }
    }
}
