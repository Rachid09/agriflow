<script setup lang="ts">
/**
 * Page technique affichant l'etat de connexion aux composants de la plateforme.
 *
 * Utile pendant le developpement pour verifier rapidement quels composants sont
 * demarres, sans consulter les journaux Docker.
 */
import { onMounted, ref } from 'vue'
import {
  composantsSurveilles,
  verifierTousLesComposants,
  type ResultatSante,
} from '@/api/santeServices'

const resultats = ref<ResultatSante[]>([])
const verificationEnCours = ref(false)
const derniereVerification = ref<string | null>(null)

async function rafraichir(): Promise<void> {
  verificationEnCours.value = true
  try {
    resultats.value = await verifierTousLesComposants()
    derniereVerification.value = new Date().toLocaleTimeString('fr-FR')
  } finally {
    verificationEnCours.value = false
  }
}

onMounted(rafraichir)
</script>

<template>
  <section class="etat-services">
    <h1>Etat des services</h1>
    <p class="sous-titre">Verification directe des endpoints techniques de chaque composant.</p>

    <div class="actions">
      <button type="button" :disabled="verificationEnCours" @click="rafraichir">
        {{ verificationEnCours ? 'Verification en cours...' : 'Rafraichir' }}
      </button>
      <span v-if="derniereVerification" class="horodatage">
        Derniere verification : {{ derniereVerification }}
      </span>
    </div>

    <table class="tableau-etat">
      <thead>
        <tr>
          <th scope="col">Composant</th>
          <th scope="col">Etat</th>
          <th scope="col">Detail</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="resultats.length === 0">
          <td :colspan="3">Verification initiale en cours...</td>
        </tr>
        <tr v-for="resultat in resultats" :key="resultat.composant.identifiant">
          <td>
            <strong>{{ resultat.composant.libelle }}</strong>
            <br />
            <small>{{ resultat.composant.commentaire }}</small>
          </td>
          <td>
            <span :class="['pastille', resultat.etat]">
              {{ resultat.etat === 'disponible' ? 'Disponible' : 'Indisponible' }}
            </span>
          </td>
          <td>{{ resultat.detail }}</td>
        </tr>
      </tbody>
    </table>

    <p class="note">
      Un composant indisponible est normal s'il n'a pas ete demarre. Voir
      <code>make aide</code> pour les commandes de demarrage.
      {{ composantsSurveilles.length }} composants surveilles.
    </p>
  </section>
</template>

<style scoped>
.etat-services {
  max-width: 52rem;
}

.sous-titre {
  color: var(--color-text-muted, #666);
  margin-top: -0.5rem;
}

.actions {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin: 1.5rem 0;
}

.horodatage {
  font-size: 0.875rem;
  color: var(--color-text-muted, #666);
}

.tableau-etat {
  width: 100%;
  border-collapse: collapse;
}

.tableau-etat th,
.tableau-etat td {
  text-align: left;
  padding: 0.6rem 0.5rem;
  border-bottom: 1px solid rgba(128, 128, 128, 0.3);
  vertical-align: top;
}

.pastille {
  display: inline-block;
  padding: 0.15rem 0.6rem;
  border-radius: 999px;
  font-size: 0.8rem;
  font-weight: 600;
}

.pastille.disponible {
  background: rgba(46, 125, 50, 0.15);
  color: #2e7d32;
}

.pastille.indisponible {
  background: rgba(198, 40, 40, 0.15);
  color: #c62828;
}

.note {
  margin-top: 1.5rem;
  font-size: 0.875rem;
  color: var(--color-text-muted, #666);
}
</style>
