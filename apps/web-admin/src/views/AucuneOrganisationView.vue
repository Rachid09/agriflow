<script setup lang="ts">
/** Affiche quand l'utilisateur n'appartient a aucune organisation. */
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { accepterInvitation } from '@/api/organisations'
import { ErreurApi } from '@/api/clientHttp'
import { useSessionStore } from '@/stores/session'

const session = useSessionStore()
const router = useRouter()
const token = ref('')
const erreur = ref<string | null>(null)

async function accepter(): Promise<void> {
  erreur.value = null
  try {
    await accepterInvitation(token.value.trim())
    await session.charger()
    await router.push({ name: 'parcelles' })
  } catch (e) {
    erreur.value = e instanceof ErreurApi ? e.message : 'Erreur inattendue.'
  }
}
</script>

<template>
  <section>
    <h1>Aucune organisation</h1>
    <p>Vous n'etes membre d'aucune organisation. Collez le jeton d'invitation recu :</p>
    <form @submit.prevent="accepter">
      <input v-model="token" placeholder="Jeton d'invitation" required size="50" />
      <button type="submit">Accepter</button>
    </form>
    <p v-if="erreur" style="color: #c0392b">{{ erreur }}</p>
  </section>
</template>
