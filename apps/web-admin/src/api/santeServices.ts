/**
 * Interrogation de l'etat de sante des composants de la plateforme.
 *
 * Utilise pour la page technique d'etat du bootstrap. Les endpoints
 * `/actuator/health` sont accessibles sans authentification (voir la
 * configuration de securite de chaque service).
 */

import { configuration } from '@/config/environnement'

export type EtatSante = 'disponible' | 'indisponible' | 'verification'

export interface ComposantSurveille {
  readonly identifiant: string
  readonly libelle: string
  readonly url: string
  readonly commentaire: string
}

export interface ResultatSante {
  readonly composant: ComposantSurveille
  readonly etat: EtatSante
  readonly detail: string
}

/**
 * Composants verifies par la page d'etat.
 *
 * Les services metier sont interroges directement (et non via la gateway) :
 * la gateway exige un jeton pour les routes metier, alors que l'objectif est
 * ici de verifier la disponibilite technique de chaque composant.
 */
export const composantsSurveilles: readonly ComposantSurveille[] = [
  {
    identifiant: 'api-gateway',
    libelle: 'API Gateway',
    url: `${configuration.apiGatewayUrl}/actuator/health`,
    commentaire: "Point d'entree unique des API",
  },
  {
    identifiant: 'organization-service',
    libelle: 'Organization Service',
    url: 'http://localhost:8081/actuator/health',
    commentaire: 'Bounded context Organization Management',
  },
  {
    identifiant: 'farm-service',
    libelle: 'Farm Service',
    url: 'http://localhost:8082/actuator/health',
    commentaire: 'Bounded context Farm Management',
  },
  {
    identifiant: 'crm-service',
    libelle: 'CRM Service',
    url: 'http://localhost:8083/actuator/health',
    commentaire: 'Bounded context Customer Relationship Management',
  },
  {
    identifiant: 'keycloak',
    libelle: 'Keycloak',
    url: `${configuration.keycloak.url}/realms/${configuration.keycloak.realm}`,
    commentaire: "Fournisseur d'identite (systeme externe)",
  },
]

const DELAI_MAXIMAL_MS = 5000

export async function verifierSante(composant: ComposantSurveille): Promise<ResultatSante> {
  try {
    const reponse = await fetch(composant.url, {
      signal: AbortSignal.timeout(DELAI_MAXIMAL_MS),
    })

    if (!reponse.ok) {
      return {
        composant,
        etat: 'indisponible',
        detail: `HTTP ${reponse.status}`,
      }
    }

    return { composant, etat: 'disponible', detail: 'Repond correctement' }
  } catch (erreur) {
    // Un composant arrete produit une erreur reseau : c'est un resultat
    // attendu de la verification, pas une anomalie de l'application.
    const detail =
      erreur instanceof Error && erreur.name === 'TimeoutError' ? 'Delai depasse' : 'Injoignable'
    return { composant, etat: 'indisponible', detail }
  }
}

export async function verifierTousLesComposants(): Promise<ResultatSante[]> {
  return Promise.all(composantsSurveilles.map(verifierSante))
}
