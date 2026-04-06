# Règles métier — Organization Management

| ID | Règle |
|---|---|
| RG-ORG-01 | Un utilisateur (`UserIdentity`) peut appartenir à plusieurs organisations, via un `Membership` distinct par organisation. |
| RG-ORG-02 | Une organisation suspendue ne peut plus effectuer d'opérations métier (dans aucun bounded context). |
| RG-ORG-03 | Une invitation ne peut être acceptée qu'une seule fois ; elle crée un `Membership` avec un statut initial défini. |
| RG-ORG-04 | Un `Membership` révoqué ne donne plus aucun droit d'accès aux données de l'organisation concernée. |
| RG-ORG-05 | Seul un administrateur d'organisation (ou un rôle métier habilité) peut inviter un nouvel utilisateur ou modifier les rôles métier d'un `Membership`. |
| RG-ORG-06 | Seul un administrateur plateforme peut créer une organisation et décider de sa suspension ou de sa réactivation. |
| RG-ORG-07 | Le code d'une organisation est obligatoire et unique globalement dans `organization_db`. |
| RG-ORG-08 | Le code est normalisé à la saisie : suppression des espaces de bordure, puis passage en majuscules. Il doit contenir entre 2 et 32 caractères et respecter le format `^[A-Z0-9]+(?:-[A-Z0-9]+)*$` (ni tiret initial ou final, ni tirets consécutifs). |
| RG-ORG-09 | Le code est **immuable** après la création : aucun endpoint de modification ne doit permettre de le changer. |
| RG-ORG-10 | Le statut d'une organisation appartient à l'ensemble fermé {`ACTIVE`, `SUSPENDED`}. Toute organisation nouvellement créée reçoit le statut `ACTIVE`. |
| RG-ORG-11 | Les seules transitions de statut autorisées sont `ACTIVE → SUSPENDED` et `SUSPENDED → ACTIVE`. |
| RG-ORG-12 | Une organisation conserve toujours au moins un `Membership` actif portant le rôle `ORG_ADMIN` : le dernier administrateur ne peut être ni révoqué ni privé de ce rôle. |
| RG-ORG-13 | Les rôles métier forment la liste fermée `ORG_ADMIN`, `FARM_MANAGER`, `SALES_MANAGER`, `MEMBER` ; un `Membership` porte au moins un rôle ([ADR-0021](../../adr/ADR-0021-adhesions-et-propagation-des-droits.md)). |
| RG-ORG-14 | Une invitation est nominative (adresse e-mail), valable 7 jours, et ne peut être acceptée que par un utilisateur dont l'e-mail Keycloak correspond. Une seule invitation en attente par adresse et par organisation. |

## Précision sur le code (RG-ORG-07 à RG-ORG-09)

L'unicité du code est protégée à **deux niveaux complémentaires** :

- une **vérification applicative**, qui produit une erreur métier explicite (HTTP 409) ;
- une **contrainte `UNIQUE` PostgreSQL**, qui garantit la cohérence en cas d'écritures concurrentes.

La vérification applicative seule ne suffit pas : deux requêtes simultanées peuvent la franchir
ensemble. La contrainte SQL est la garantie ultime.

Exemples de codes valides : `ATLAS`, `FARM-001`, `COOP-CASA-12`.

## Précision sur les statuts (RG-ORG-10, RG-ORG-11)

`TRIAL` ne figure **pas** parmi les statuts d'une organisation : il relèvera du futur domaine
Subscription. Mélanger un état commercial d'abonnement avec l'état opérationnel du tenant rendrait
indissociables deux notions qui évoluent indépendamment.

`ARCHIVED`, `DELETED` et `PENDING` sont également exclus : aucune règle documentée ne les définit, et
la suppression physique d'une organisation n'est pas prévue.

## Précision sur RG-ORG-02

La suspension d'une organisation doit être **propagée** aux autres bounded contexts (Farm Management, CRM,
Sales Management) via l'événement `OrganizationSuspended`, afin que chaque service bloque localement les
opérations métier pour ce tenant sans dépendre d'un appel synchrone systématique à
`organization-service`. Voir [ADR-0006](../../adr/ADR-0006-coherence-distribuee.md) pour la discussion sur
le délai de propagation acceptable (cohérence à terme).

## Décisions ouvertes

- Q10. Délai maximal acceptable de propagation de `OrganizationSuspended` avant qu'une opération bloquée
  soit garantie dans tous les services (SLA de propagation interne).
