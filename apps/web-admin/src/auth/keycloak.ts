/**
 * Authentification OIDC aupres de Keycloak (ADR-0004, ADR-0023).
 *
 * - Flux Authorization Code + PKCE (S256) : aucun secret dans le navigateur.
 * - Le jeton reste EN MEMOIRE (jamais dans localStorage) : un script injecte
 *   (XSS) ne peut pas le lire depuis le stockage persistant.
 * - `login-required` : l'application entiere exige une session. Keycloak
 *   redirige vers sa page de connexion puis revient sur l'application.
 */

import Keycloak from 'keycloak-js'
import { configuration } from '@/config/environnement'

const keycloak = new Keycloak({
  url: configuration.keycloak.url,
  realm: configuration.keycloak.realm,
  clientId: configuration.keycloak.clientId,
})

/** Marge de renouvellement : un jeton expirant dans moins de 30 s est rafraichi. */
const MARGE_RENOUVELLEMENT_S = 30

export interface Utilisateur {
  readonly id: string
  readonly email: string | null
  readonly nomUtilisateur: string | null
  readonly estAdministrateurPlateforme: boolean
}

export async function initialiserAuthentification(): Promise<void> {
  await keycloak.init({
    onLoad: 'login-required',
    pkceMethod: 'S256',
    checkLoginIframe: false,
  })
}

/**
 * Retourne un jeton d'acces valide, rafraichi si necessaire.
 * En cas d'echec du rafraichissement (session expiree), relance la connexion.
 */
export async function obtenirJetonValide(): Promise<string | null> {
  if (!keycloak.authenticated) return null
  try {
    await keycloak.updateToken(MARGE_RENOUVELLEMENT_S)
  } catch {
    await keycloak.login()
    return null
  }
  return keycloak.token ?? null
}

export function utilisateurCourant(): Utilisateur | null {
  const jeton = keycloak.tokenParsed
  if (!jeton?.sub) return null
  const rolesRealm: string[] = jeton.realm_access?.roles ?? []
  return {
    id: jeton.sub,
    email: (jeton.email as string | undefined) ?? null,
    nomUtilisateur: (jeton.preferred_username as string | undefined) ?? null,
    estAdministrateurPlateforme: rolesRealm.includes('agriflow-platform-admin'),
  }
}

export function deconnecter(): Promise<void> {
  return keycloak.logout({ redirectUri: window.location.origin })
}
