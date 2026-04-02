# Vision produit

## Positionnement

AgriFlow ERP est un projet **pédagogique et professionnel** dont l'objectif est de simuler un véritable
ERP/CRM SaaS multi-tenant destiné aux organisations agricoles : exploitations individuelles, coopératives
agricoles, négociants et prestataires de services agricoles.

Le projet sert deux objectifs simultanés :

- **Pédagogique** : apprendre et démontrer la construction d'un système en architecture microservices,
  avec les problématiques réelles associées (multi-tenancy, cohérence distribuée, sécurité, événementiel).
- **Professionnel** : produire une base crédible et réutilisable, avec une rigueur de conception proche
  d'un produit réel destiné à être exploité.

## Marché de référence

Le marché initial de référence est le **Maroc**, et plus largement les **organisations francophones**.

Ce choix oriente :
- la langue de la documentation et, à terme, de l'interface utilisateur (français) ;
- certaines hypothèses métier implicites (organisation du monde agricole marocain/francophone).

L'architecture technique doit néanmoins rester **internationalisable** (pas de dépendance dure à une
langue, une devise ou une réglementation locale dans le cœur du domaine).

## Non-objectifs explicites du MVP

- Le MVP **n'intègre pas** les exigences réglementaires complexes de facturation électronique (françaises
  ou marocaines). Ces exigences seront traitées ultérieurement dans un **Billing Service** dédié (backlog).
- Le MVP ne vise pas la haute disponibilité multi-région (voir
  [04-hypotheses-volumetrie.md](04-hypotheses-volumetrie.md)).

## Architecture cible

- Architecture **microservices** dans un **monorepo**.
- Pas d'ERP Core monolithique : chaque capacité métier majeure est portée par un service dédié.
- Chaque service est indépendamment construisible et déployable, possède ses propres données, et
  communique avec les autres via API ou événements (jamais par accès direct à une base tierce).

Voir [01-architecture/](../01-architecture/01-bounded-contexts.md) pour le détail architectural.

## Décisions ouvertes

- Q1. Extension géographique au-delà du Maroc/francophonie à moyen terme : aucune contrainte technique
  connue ne s'y oppose, mais aucun calendrier n'est fixé.
