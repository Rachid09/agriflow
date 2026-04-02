# Dépannage

## Un conteneur s'arrête avec « No space left on device »

**Cause la plus fréquente** : Docker Desktop dispose de son **propre disque virtuel**, distinct de
celui de la machine. Un `df -h` montrant de l'espace libre sur l'hôte ne garantit pas que Docker en
ait.

Ce cas s'est produit pendant le bootstrap : Kafka s'est arrêté alors que l'hôte disposait de 8 Go
libres, la VM Docker étant saturée par 12,7 Go de cache de build.

```bash
# Diagnostiquer
docker system df

# Libérer le cache de build (sans risque : il se régénère)
docker builder prune -f

# Supprimer les images inutilisées (vérifier la liste avant)
docker image prune -a
```

Si Kafka s'est arrêté en cours d'écriture, son volume peut être corrompu :

```bash
make arreter
docker volume rm agriflow-kafka-data
make infra-demarrer
```

## Un port est déjà utilisé

```bash
lsof -nP -iTCP:8000 -sTCP:LISTEN
```

Tous les ports sont configurables dans `.env`. Les ports 5432 et 8080, très souvent occupés, sont
déjà évités par défaut (5433 et 8000).

## Keycloak ne démarre pas

**Cause fréquente** : une clé inconnue dans le fichier de realm. Le parseur Keycloak est strict et
rejette tout champ non reconnu — y compris des clés de commentaire.

```bash
docker compose --env-file .env -f platform/compose/docker-compose.yml logs keycloak | grep ERROR
```

Après correction du realm, l'import n'est pas rejoué automatiquement (stratégie `IGNORE_EXISTING`) :

```bash
make nettoyer-donnees
make infra-demarrer
```

## Les bases de données ne sont pas créées

Le script d'initialisation ne s'exécute **qu'une seule fois**, sur un volume vide. Si vous le modifiez
ou si la première exécution a échoué :

```bash
make arreter
docker volume rm agriflow-postgres-data
make infra-demarrer
make verifier-isolation
```

> Le script doit rester compatible POSIX `sh` : l'image PostgreSQL Alpine ne fournit pas `bash`.

## `mvnw` : permission refusée

```bash
chmod +x services/mvnw
```

## Un service ne démarre pas : échec de validation du jeton

Vérifier que Keycloak est démarré et que l'issuer correspond exactement :

```bash
curl -s http://localhost:8180/realms/agriflow | python3 -m json.tool | head -5
```

L'issuer doit être **identique** côté navigateur et côté services, sinon la validation échoue sur le
champ `issuer`. Il est fixé par `KC_HOSTNAME` dans Compose.

## Conflit de dépendances npm (`ERESOLVE`)

Aligner les versions en conflit dans `package.json` plutôt que d'utiliser `--legacy-peer-deps`, qui
masque le problème sans le résoudre.

## Le frontend affiche « Configuration manquante »

Le fichier `.env` du frontend est absent :

```bash
cp apps/web-admin/.env.example apps/web-admin/.env
```

## L'image du frontend démarre puis s'arrête

Si nginx échoue sur `/run/nginx.pid` : en exécution non-root, il ne peut pas écrire à cet emplacement.
Le Dockerfile redirige déjà le PID vers `/tmp`. Vérifier que cette directive n'a pas été retirée.

## Tout réinitialiser

```bash
make arreter
make nettoyer
make nettoyer-donnees   # DESTRUCTIF
make infra-demarrer
make sante
```

## Diagnostic général

```bash
make verifier-prerequis
make sante
make journaux
```
