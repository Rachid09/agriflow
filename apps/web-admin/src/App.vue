<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
import { deconnecter } from '@/auth/keycloak'
import { useSessionStore } from '@/stores/session'

const session = useSessionStore()

function changerOrganisation(evenement: Event): void {
  session.choisirOrganisation((evenement.target as HTMLSelectElement).value)
  // Les vues observent organisationCouranteId et se rechargent seules.
}
</script>

<template>
  <div class="application">
    <header class="entete">
      <div class="marque">
        <span class="nom">AgriFlow ERP</span>
      </div>
      <nav class="navigation">
        <RouterLink to="/">Accueil</RouterLink>
        <RouterLink to="/parcelles">Parcelles</RouterLink>
        <!-- A VOUS : lien vers /cycles-culture -->
        <RouterLink to="/etat-services">Etat des services</RouterLink>
      </nav>
      <div class="session">
        <select
          v-if="session.adhesions.length"
          :value="session.organisationCouranteId ?? ''"
          @change="changerOrganisation"
        >
          <option v-for="a in session.adhesions" :key="a.organizationId" :value="a.organizationId">
            {{ a.organizationName }} ({{ a.roles.join(', ') }})
          </option>
        </select>
        <span>{{ session.utilisateur?.email ?? session.utilisateur?.nomUtilisateur }}</span>
        <button type="button" @click="deconnecter()">Deconnexion</button>
      </div>
    </header>

    <main class="contenu">
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.application {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.entete {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1.5rem;
  padding: 1rem 2rem;
  border-bottom: 1px solid rgba(128, 128, 128, 0.3);
  flex-wrap: wrap;
}
.nom {
  font-size: 1.15rem;
  font-weight: 700;
}
.navigation,
.session {
  display: flex;
  gap: 1rem;
  align-items: center;
}
.navigation a.router-link-exact-active {
  font-weight: 600;
  text-decoration: underline;
}
.contenu {
  flex: 1;
  padding: 2rem;
}
</style>
