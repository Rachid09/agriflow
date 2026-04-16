import { createRouter, createWebHistory } from 'vue-router'
import AccueilView from '@/views/AccueilView.vue'
import { useSessionStore } from '@/stores/session'

/**
 * Routeur de l'application d'administration.
 *
 * L'authentification est garantie avant le montage (main.ts, login-required).
 * La garde ci-dessous gere le second prerequis : les pages marquees
 * `meta.exigeOrganisation` ont besoin d'une organisation courante (X-Tenant-Id).
 */
declare module 'vue-router' {
  interface RouteMeta {
    exigeOrganisation?: boolean
  }
}

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', name: 'accueil', component: AccueilView },
    {
      path: '/parcelles',
      name: 'parcelles',
      component: () => import('@/views/ParcellesView.vue'),
      meta: { exigeOrganisation: true },
    },
    // A VOUS : ajoutez ici la route /cycles-culture (voir docs/05-developpement/16-premiere-fonctionnalite.md).
    {
      path: '/aucune-organisation',
      name: 'aucune-organisation',
      component: () => import('@/views/AucuneOrganisationView.vue'),
    },
    {
      path: '/etat-services',
      name: 'etat-services',
      component: () => import('@/views/EtatServicesView.vue'),
    },
  ],
})

router.beforeEach((to) => {
  if (to.meta.exigeOrganisation && !useSessionStore().organisationCourante) {
    return { name: 'aucune-organisation' }
  }
})

export default router
