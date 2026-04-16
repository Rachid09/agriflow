<script setup lang="ts">
/**
 * Parcelles de l'organisation courante — FONCTIONNALITE DE REFERENCE.
 *
 * Schema a reproduire : etat local (chargement / erreur / donnees), appel via
 * le module api/, rechargement quand l'organisation courante change, bouton
 * d'ecriture masque si le role ne le permet pas (le service re-verifie).
 */
import { ref, watch } from 'vue'
import { creerParcelle, listerParcelles, type Parcelle } from '@/api/parcelles'
import { ErreurApi } from '@/api/clientHttp'
import { useSessionStore } from '@/stores/session'

const session = useSessionStore()

const parcelles = ref<Parcelle[]>([])
const chargement = ref(false)
const erreur = ref<string | null>(null)
const formulaire = ref({ name: '', areaHectares: 1, location: '' })

function messageErreur(e: unknown): string {
  return e instanceof ErreurApi
    ? `${e.message} (correlationId : ${e.correlationId})`
    : 'Erreur inattendue.'
}

async function charger(): Promise<void> {
  chargement.value = true
  erreur.value = null
  try {
    parcelles.value = await listerParcelles()
  } catch (e) {
    erreur.value = messageErreur(e)
  } finally {
    chargement.value = false
  }
}

async function creer(): Promise<void> {
  erreur.value = null
  try {
    const location = formulaire.value.location.trim()
    await creerParcelle({
      name: formulaire.value.name.trim(),
      areaHectares: formulaire.value.areaHectares,
      location: location === '' ? undefined : location,
    })
    formulaire.value = { name: '', areaHectares: 1, location: '' }
    await charger()
  } catch (e) {
    erreur.value = messageErreur(e)
  }
}

// immediate : charge au montage ; puis a chaque changement d'organisation.
watch(() => session.organisationCouranteId, charger, { immediate: true })
</script>

<template>
  <section>
    <h1>Parcelles</h1>

    <p v-if="erreur" class="erreur">{{ erreur }}</p>

    <form
      v-if="session.aRole('ORG_ADMIN', 'FARM_MANAGER')"
      class="formulaire"
      @submit.prevent="creer"
    >
      <input v-model="formulaire.name" placeholder="Nom" required maxlength="120" />
      <input
        v-model.number="formulaire.areaHectares"
        type="number"
        min="0.0001"
        step="0.0001"
        required
      />
      <input v-model="formulaire.location" placeholder="Localisation (optionnel)" maxlength="200" />
      <button type="submit">Creer</button>
    </form>

    <p v-if="chargement">Chargement…</p>
    <table v-else-if="parcelles.length" class="tableau">
      <thead>
        <tr>
          <th>Nom</th>
          <th>Surface (ha)</th>
          <th>Localisation</th>
          <th>Creee le</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="p in parcelles" :key="p.id">
          <td>{{ p.name }}</td>
          <td>{{ p.areaHectares }}</td>
          <td>{{ p.location ?? '—' }}</td>
          <td>{{ new Date(p.createdAt).toLocaleDateString() }}</td>
        </tr>
      </tbody>
    </table>
    <p v-else>Aucune parcelle.</p>
  </section>
</template>

<style scoped>
.formulaire {
  display: flex;
  gap: 0.5rem;
  margin: 1rem 0;
  flex-wrap: wrap;
}
.tableau {
  border-collapse: collapse;
  width: 100%;
}
.tableau th,
.tableau td {
  text-align: left;
  padding: 0.4rem 0.6rem;
  border-bottom: 1px solid rgba(128, 128, 128, 0.3);
}
.erreur {
  color: #c0392b;
}
</style>
