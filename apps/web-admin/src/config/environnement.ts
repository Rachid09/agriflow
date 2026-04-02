/**
 * Configuration applicative issue des variables d'environnement Vite.
 *
 * ATTENTION : toute variable prefixee `VITE_` est incluse dans le bundle et
 * donc PUBLIQUE. Aucun secret ne doit y figurer.
 *
 * Les valeurs sont validees au demarrage : une configuration incorrecte doit
 * echouer immediatement et de maniere explicite, plutot que de produire des
 * erreurs incomprehensibles a l'usage.
 */

interface ConfigurationApplication {
  readonly apiGatewayUrl: string
  readonly keycloak: {
    readonly url: string
    readonly realm: string
    readonly clientId: string
  }
  readonly environnement: string
}

function lireVariableObligatoire(nom: string, valeur: string | undefined): string {
  if (!valeur || valeur.trim() === '') {
    throw new Error(
      `Configuration manquante : ${nom}. Verifiez le fichier .env (voir .env.example a la racine du depot).`,
    )
  }
  return valeur
}

export const configuration: ConfigurationApplication = {
  apiGatewayUrl: lireVariableObligatoire(
    'VITE_API_GATEWAY_URL',
    import.meta.env.VITE_API_GATEWAY_URL,
  ),
  keycloak: {
    url: lireVariableObligatoire('VITE_KEYCLOAK_URL', import.meta.env.VITE_KEYCLOAK_URL),
    realm: lireVariableObligatoire('VITE_KEYCLOAK_REALM', import.meta.env.VITE_KEYCLOAK_REALM),
    clientId: lireVariableObligatoire(
      'VITE_KEYCLOAK_CLIENT_ID',
      import.meta.env.VITE_KEYCLOAK_CLIENT_ID,
    ),
  },
  environnement: import.meta.env.MODE,
}
