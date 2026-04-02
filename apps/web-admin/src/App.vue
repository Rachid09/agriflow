<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <div class="application">
    <header class="entete">
      <div class="marque">
        <span class="nom">AgriFlow ERP</span>
        <span class="etiquette">bootstrap</span>
      </div>
      <nav class="navigation">
        <RouterLink to="/">Accueil</RouterLink>
        <RouterLink to="/etat-services">Etat des services</RouterLink>
      </nav>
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
  gap: 2rem;
  padding: 1rem 2rem;
  border-bottom: 1px solid rgba(128, 128, 128, 0.3);
  flex-wrap: wrap;
}

.marque {
  display: flex;
  align-items: baseline;
  gap: 0.6rem;
}

.nom {
  font-size: 1.15rem;
  font-weight: 700;
}

.etiquette {
  font-size: 0.7rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  padding: 0.1rem 0.45rem;
  border-radius: 3px;
  background: rgba(217, 131, 36, 0.15);
  color: #d98324;
}

.navigation {
  display: flex;
  gap: 1.25rem;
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
