# api-gateway

Point d'entrée unique des API AgriFlow.

| Élément | Valeur |
|---|---|
| Port (hôte) | 8000 |
| Port (conteneur) | 8080 |
| Base de données | **aucune** |

> Le port hôte 8000 est utilisé plutôt que 8080, ce dernier étant fréquemment occupé sur un poste de
> développement.

## Responsabilités

- Routage vers les services métier.
- Validation **locale** des JWT Keycloak (JWKS, sans appel réseau par requête).
- Création et propagation du correlation ID.
- Configuration CORS.
- Délais d'attente raisonnables sur les appels sortants.

## Ce que la gateway ne fait pas

- **Aucune règle métier.**
- **Aucun accès à une base de données** — propriété vérifiée par un test automatisé
  (`GatewayRoutingConfigurationTest`).
- Aucune transformation profonde des modèles métier.
- Aucune session côté serveur : la gateway est entièrement sans état.
- Aucun appel à Keycloak par requête : la validation locale de la signature suffit
  ([ADR-0004](../../docs/adr/ADR-0004-keycloak-et-jwt.md)).

## Routes configurées

| Préfixe | Destination |
|---|---|
| `/api/v1/organizations/**`, `/api/v1/memberships/**` | organization-service |
| `/api/v1/plots/**`, `/api/v1/crop-cycles/**`, `/api/v1/harvests/**` | farm-service |
| `/api/v1/leads/**`, `/api/v1/customers/**` | crm-service |

Ces routes sont **préparées** : les services ne les exposent pas encore et renverront une erreur 404
une fois la requête authentifiée.

Les destinations sont externalisées (`ORGANIZATION_SERVICE_URI`, etc.) et surchargeables par
environnement.

## Sécurité

| Route | Accès |
|---|---|
| `/actuator/health/**`, `/actuator/info` | public |
| `OPTIONS` (préflight CORS) | public |
| tout le reste | JWT valide requis |

Vérification rapide :

```bash
curl -o /dev/null -w "%{http_code}\n" http://localhost:8000/api/v1/organizations
# 401 attendu sans jeton
```

CORS : les origines autorisées sont listées explicitement (`CORS_ALLOWED_ORIGINS`). Aucun caractère
générique n'est utilisé, celui-ci étant incompatible avec `allowCredentials` et constituant une
faiblesse de sécurité.

## Commandes

```bash
../mvnw clean test
../mvnw spring-boot:run
docker build -f Dockerfile -t agriflow/api-gateway:dev ..
```

## Technologie

Spring Cloud Gateway (WebFlux), train Spring Cloud 2025.1.x, compatible Spring Boot 4.1.

Le filtre de correlation ID est une variante réactive (`CorrelationIdWebFilter`) : le MDC de SLF4J
n'étant pas fiable en WebFlux, l'identifiant est porté par les attributs de l'échange.
