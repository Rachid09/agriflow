# ADR-0022 — Résolution du tenant courant et fiabilité des consommateurs

## Statut

**Accepted**

## Contexte

[ADR-0021](ADR-0021-adhesions-et-propagation-des-droits.md) retient des projections locales pour
propager les adhésions. Il reste à décider comment un service connaît l'organisation visée par une
requête, et comment ses consommateurs Kafka tolèrent doublons, désordre et échecs
([ADR-0008](ADR-0008-evenements-metier.md), mécanismes jusqu'ici `Proposed`).

## Décision

### Tenant courant

- Le client envoie l'organisation choisie dans l'en-tête **`X-Tenant-Id`**.
- Le service vérifie dans sa projection locale une adhésion **active** de l'utilisateur (`sub` du JWT)
  dans ce tenant. Sinon : **403**. En-tête absent : **400**.
- Écriture : rôle métier autorisé et tenant `ACTIVE` exigés (sinon **409**, RG-ORG-02).
- Toutes les requêtes de persistance prennent le `tenant_id` en paramètre. Une ressource d'un autre
  tenant est indistinguable d'une ressource absente (**404**).

### Consommateurs

- **Idempotent Consumer** : l'`eventId` est inséré dans `processed_events` dans la même transaction que
  l'effet. Un événement déjà présent est ignoré.
- **Désordre entre topics** : chaque projection conserve l'`occurredAt` du dernier événement appliqué et
  ignore un événement plus ancien. Une adhésion révoquée n'est jamais réactivée par un événement en retard.
- **Retry avec backoff** exponentiel (4 tentatives, 1 s, ×2), puis **Dead Letter Topic** `<topic>.dlt`,
  créé par le service consommateur. Un message illisible part directement en DLT.
- **Correlation ID** : repris de l'enveloppe et placé dans le MDC pendant le traitement.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| Tenant dans un claim JWT | Un utilisateur multi-organisations devrait changer de jeton pour changer d'organisation ; le claim resterait à vérifier contre l'adhésion. |
| Tenant dans l'URL (`/tenants/{id}/plots`) | Valable, mais alourdit chaque route ; l'en-tête garde des URL de ressources stables. |
| Déduplication en mémoire | Perdue au redémarrage ; incompatible avec plusieurs instances. |
| Retry bloquant sans DLT | Un message empoisonné bloquerait la partition indéfiniment. |

## Conséquences

- Le frontend envoie `X-Tenant-Id` sur toutes les requêtes métier (sélecteur d'organisation).
- Un utilisateur nouvellement invité accède aux autres services après propagation de `MembershipCreated`.
- `processed_events` croît avec le trafic ; une purge par rétention sera nécessaire.
