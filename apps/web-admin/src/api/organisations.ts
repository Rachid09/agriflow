/**
 * API de l'organization-service (via la gateway).
 * Ces appels ne portent pas de X-Tenant-Id : l'organisation est dans l'URL.
 */

import { appelerApi } from './clientHttp'

export type RoleMetier = 'ORG_ADMIN' | 'FARM_MANAGER' | 'SALES_MANAGER' | 'MEMBER'

/** Reponse de GET /api/v1/memberships/me : une ligne par organisation de l'utilisateur. */
export interface MonAdhesion {
  readonly membershipId: string
  readonly organizationId: string
  readonly organizationCode: string
  readonly organizationName: string
  readonly organizationStatus: 'ACTIVE' | 'SUSPENDED'
  readonly roles: RoleMetier[]
}

export async function listerMesAdhesions(): Promise<MonAdhesion[]> {
  return (await appelerApi<MonAdhesion[]>('/api/v1/memberships/me')).donnees
}

export async function accepterInvitation(token: string): Promise<void> {
  await appelerApi('/api/v1/invitations/accept', { methode: 'POST', corps: { token } })
}
