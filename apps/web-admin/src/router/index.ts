import { createRouter, createWebHistory } from 'vue-router'
import AccueilView from '@/views/AccueilView.vue'

/**
 * Routeur de l'application d'administration.
 *
 * Seules des routes techniques sont declarees : aucune route metier n'existe a
 * ce stade du bootstrap.
 *
 * Point d'integration prevu : une garde de navigation verifiera
 * l'authentification Keycloak lorsque celle-ci sera mise en place
 * (voir docs/05-developpement/06-frontend.md).
 */
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'accueil',
      component: AccueilView,
    },
    {
      path: '/etat-services',
      name: 'etat-services',
      // Chargement differe : cette page n'est pas necessaire au premier affichage.
      component: () => import('@/views/EtatServicesView.vue'),
    },
  ],
})

export default router
