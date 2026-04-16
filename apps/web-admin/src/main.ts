import './assets/main.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'
import { initialiserAuthentification, obtenirJetonValide } from './auth/keycloak'
import { definirFournisseurDeJeton, definirFournisseurDeTenant } from './api/clientHttp'
import { useSessionStore } from './stores/session'

/**
 * Ordre de demarrage :
 * 1. connexion Keycloak (redirection si pas de session) ;
 * 2. branchement du client HTTP sur le jeton et l'organisation courante ;
 * 3. chargement de la session (GET /memberships/me) ;
 * 4. montage de l'application.
 */
async function demarrer(): Promise<void> {
  await initialiserAuthentification()

  const app = createApp(App)
  app.use(createPinia())

  const session = useSessionStore()
  definirFournisseurDeJeton(obtenirJetonValide)
  definirFournisseurDeTenant(() => session.organisationCouranteId)
  await session.charger()

  app.use(router)
  app.mount('#app')
}

demarrer().catch((erreur: unknown) => {
  document.body.textContent = `Demarrage impossible : ${String(erreur)}`
  console.error(erreur)
})
