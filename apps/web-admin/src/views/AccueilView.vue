<script setup lang="ts">
/**
 * Page d'accueil technique du bootstrap.
 *
 * Elle indique l'etat du projet et n'affiche aucune donnee metier : aucune
 * fonctionnalite metier n'est implementee a ce stade.
 */
import { configuration } from '@/config/environnement'
</script>

<template>
  <section class="accueil">
    <h1>AgriFlow ERP — Administration</h1>
    <p class="sous-titre">ERP/CRM SaaS multi-tenant pour les organisations agricoles</p>

    <div class="avertissement">
      <strong>Bootstrap technique</strong>
      <p>
        Cette application est un squelette technique. Aucune fonctionnalite metier (organisations,
        parcelles, clients, commandes) n'est implementee a ce stade.
      </p>
    </div>

    <dl class="informations">
      <dt>Environnement</dt>
      <dd>{{ configuration.environnement }}</dd>

      <dt>API Gateway</dt>
      <dd>{{ configuration.apiGatewayUrl }}</dd>

      <dt>Keycloak (realm)</dt>
      <dd>{{ configuration.keycloak.url }} / {{ configuration.keycloak.realm }}</dd>
    </dl>

    <p>
      <RouterLink to="/etat-services" class="lien-action">
        Consulter l'etat des services
      </RouterLink>
    </p>
  </section>
</template>

<style scoped>
.accueil {
  max-width: 48rem;
}

.sous-titre {
  color: var(--color-text-muted, #666);
  margin-top: -0.5rem;
}

.avertissement {
  border-left: 4px solid #d98324;
  background: rgba(217, 131, 36, 0.08);
  padding: 0.75rem 1rem;
  margin: 1.5rem 0;
}

.avertissement p {
  margin: 0.5rem 0 0;
}

.informations {
  display: grid;
  grid-template-columns: max-content 1fr;
  gap: 0.5rem 1.5rem;
  margin: 1.5rem 0;
}

.informations dt {
  font-weight: 600;
}

.informations dd {
  margin: 0;
  font-family: monospace;
}

.lien-action {
  display: inline-block;
  margin-top: 1rem;
  font-weight: 600;
}
</style>
