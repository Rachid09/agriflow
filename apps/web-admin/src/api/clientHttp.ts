/**
 * Client HTTP centralise de l'application.
 *
 * Tous les appels aux API passent par ce module (jamais de `fetch` direct dans
 * un composant). Il ajoute a chaque requete :
 * - `Authorization: Bearer <jeton>` (jeton rafraichi si necessaire) ;
 * - `X-Tenant-Id` : l'organisation courante (ADR-0022), si l'appel en depend ;
 * - `X-Correlation-Id` : pour retrouver la requete dans les logs des services.
 *
 * Les erreurs des services sont au format Problem Details (RFC 9457) : elles
 * sont converties en `ErreurApi` portant le code metier (`errorCode`).
 */

import { configuration } from '@/config/environnement'

export interface ReponseApi<T> {
  readonly donnees: T
  readonly correlationId: string | null
}

export class ErreurApi extends Error {
  constructor(
    message: string,
    readonly statut: number,
    readonly correlationId: string | null,
    readonly codeErreur: string | null = null,
  ) {
    super(message)
    this.name = 'ErreurApi'
  }
}

type FournisseurDeJeton = () => Promise<string | null> | string | null
type FournisseurDeTenant = () => string | null

let fournisseurDeJeton: FournisseurDeJeton = () => null
let fournisseurDeTenant: FournisseurDeTenant = () => null

/** Branche par main.ts sur l'authentification Keycloak. */
export function definirFournisseurDeJeton(fournisseur: FournisseurDeJeton): void {
  fournisseurDeJeton = fournisseur
}

/** Branche par main.ts sur l'organisation courante du store de session. */
export function definirFournisseurDeTenant(fournisseur: FournisseurDeTenant): void {
  fournisseurDeTenant = fournisseur
}

export interface OptionsAppel {
  readonly methode?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  readonly corps?: unknown
  /** `true` pour les API d'un service metier cloisonne par organisation (farm, crm...). */
  readonly avecTenant?: boolean
}

interface ProblemDetail {
  readonly title?: string
  readonly detail?: string
  readonly errorCode?: string
  readonly correlationId?: string
}

export async function appelerApi<T>(
  chemin: string,
  options: OptionsAppel = {},
): Promise<ReponseApi<T>> {
  const correlationId = crypto.randomUUID()
  const jeton = await fournisseurDeJeton()

  const entetes = new Headers({ Accept: 'application/json', 'X-Correlation-Id': correlationId })
  if (jeton) entetes.set('Authorization', `Bearer ${jeton}`)
  if (options.corps !== undefined) entetes.set('Content-Type', 'application/json')
  if (options.avecTenant) {
    const tenant = fournisseurDeTenant()
    if (!tenant) {
      throw new ErreurApi('Aucune organisation selectionnee.', 0, null, 'NO_TENANT_SELECTED')
    }
    entetes.set('X-Tenant-Id', tenant)
  }

  const reponse = await fetch(`${configuration.apiGatewayUrl}${chemin}`, {
    method: options.methode ?? 'GET',
    headers: entetes,
    body: options.corps !== undefined ? JSON.stringify(options.corps) : undefined,
  })

  const correlationIdReponse = reponse.headers.get('X-Correlation-Id') ?? correlationId

  if (!reponse.ok) {
    const probleme = await lireProbleme(reponse)
    throw new ErreurApi(
      probleme?.detail ?? probleme?.title ?? `Appel a ${chemin} en echec (HTTP ${reponse.status})`,
      reponse.status,
      probleme?.correlationId ?? correlationIdReponse,
      probleme?.errorCode ?? null,
    )
  }

  const donnees = (reponse.status === 204 ? undefined : await reponse.json()) as T
  return { donnees, correlationId: correlationIdReponse }
}

async function lireProbleme(reponse: Response): Promise<ProblemDetail | null> {
  try {
    return (await reponse.json()) as ProblemDetail
  } catch {
    return null
  }
}
