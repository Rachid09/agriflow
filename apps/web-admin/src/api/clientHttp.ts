/**
 * Client HTTP centralise de l'application.
 *
 * Tous les appels aux API passent par ce module, ce qui garantit un traitement
 * homogene du correlation ID, des erreurs et — ulterieurement — du jeton
 * d'authentification.
 *
 * Choix : l'API `fetch` native est utilisee plutot qu'une bibliotheque tierce.
 * Les besoins actuels (quelques requetes GET) ne justifient pas une dependance
 * supplementaire ; ce choix pourra etre revu si l'interception de requetes
 * devient reellement necessaire.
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
  ) {
    super(message)
    this.name = 'ErreurApi'
  }
}

/**
 * Fournit le jeton d'acces courant.
 *
 * Point d'integration prevu pour Keycloak : l'authentification n'est pas
 * implementee dans le bootstrap. Cette fonction sera remplacee par la
 * recuperation du jeton reel (voir docs/05-developpement/06-frontend.md).
 */
let fournisseurDeJeton: () => string | null = () => null

export function definirFournisseurDeJeton(fournisseur: () => string | null): void {
  fournisseurDeJeton = fournisseur
}

function genererCorrelationId(): string {
  return crypto.randomUUID()
}

export async function appelerApi<T>(
  chemin: string,
  options: RequestInit = {},
): Promise<ReponseApi<T>> {
  const correlationId = genererCorrelationId()
  const jeton = fournisseurDeJeton()

  const entetes = new Headers(options.headers)
  entetes.set('Accept', 'application/json')
  entetes.set('X-Correlation-Id', correlationId)
  if (jeton) {
    entetes.set('Authorization', `Bearer ${jeton}`)
  }

  const reponse = await fetch(`${configuration.apiGatewayUrl}${chemin}`, {
    ...options,
    headers: entetes,
  })

  const correlationIdReponse = reponse.headers.get('X-Correlation-Id') ?? correlationId

  if (!reponse.ok) {
    throw new ErreurApi(
      `Appel a ${chemin} en echec (HTTP ${reponse.status})`,
      reponse.status,
      correlationIdReponse,
    )
  }

  const donnees = (await reponse.json()) as T
  return { donnees, correlationId: correlationIdReponse }
}
