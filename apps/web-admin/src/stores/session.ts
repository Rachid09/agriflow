/**
 * Store de session : utilisateur connecte, ses organisations, organisation courante.
 *
 * L'organisation courante alimente l'en-tete X-Tenant-Id (voir main.ts). Son
 * identifiant est memorise dans localStorage : ce n'est PAS un secret (le
 * service re-verifie l'adhesion a chaque requete), seulement une preference.
 *
 * Les roles exposes ici servent a l'ERGONOMIE (masquer un bouton). La securite
 * reelle reste cote service : ne jamais s'y fier pour proteger une donnee.
 */

import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { utilisateurCourant, type Utilisateur } from '@/auth/keycloak'
import { listerMesAdhesions, type MonAdhesion, type RoleMetier } from '@/api/organisations'

const CLE_ORGANISATION = 'agriflow.organisationCourante'

export const useSessionStore = defineStore('session', () => {
  const utilisateur = ref<Utilisateur | null>(null)
  const adhesions = ref<MonAdhesion[]>([])
  const organisationCouranteId = ref<string | null>(localStorage.getItem(CLE_ORGANISATION))

  const organisationCourante = computed(
    () => adhesions.value.find((a) => a.organizationId === organisationCouranteId.value) ?? null,
  )

  function aRole(...roles: RoleMetier[]): boolean {
    return organisationCourante.value?.roles.some((r) => roles.includes(r)) ?? false
  }

  async function charger(): Promise<void> {
    utilisateur.value = utilisateurCourant()
    adhesions.value = await listerMesAdhesions()
    // Organisation memorisee invalide (adhesion revoquee...) : on prend la premiere.
    if (!organisationCourante.value) {
      choisirOrganisation(adhesions.value[0]?.organizationId ?? null)
    }
  }

  function choisirOrganisation(id: string | null): void {
    organisationCouranteId.value = id
    if (id) localStorage.setItem(CLE_ORGANISATION, id)
    else localStorage.removeItem(CLE_ORGANISATION)
  }

  return {
    utilisateur,
    adhesions,
    organisationCouranteId,
    organisationCourante,
    aRole,
    charger,
    choisirOrganisation,
  }
})
