#!/usr/bin/env sh
# =============================================================================
# Initialisation PostgreSQL — AgriFlow ERP (developpement local)
#
# Cree une base logique ET un utilisateur dedie par microservice, conformement a
# ADR-0001 et ADR-0007.
#
# Principe applique : chaque utilisateur a acces UNIQUEMENT a sa propre base.
# Toute tentative d'acces a la base d'un autre service doit echouer.
# Cette isolation est verifiee automatiquement par
# scripts/verifier-isolation-bases.sh
#
# Ce script est execute automatiquement par l'image officielle PostgreSQL, au
# tout premier demarrage uniquement (volume de donnees vide).
#
# ATTENTION : les mots de passe proviennent de variables d'environnement
# definies dans .env. Ce sont des valeurs de DEVELOPPEMENT LOCAL uniquement.
# =============================================================================

# L'image PostgreSQL est basee sur Alpine : elle ne fournit pas bash.
# Le script reste donc strictement compatible POSIX sh.
set -eu

echo "[AgriFlow] Initialisation des bases et des utilisateurs..."

# Cree une base et son utilisateur dedie, puis revoque les droits par defaut.
creer_base_et_utilisateur() {
  local db_name="$1"
  local db_user="$2"
  local db_password="$3"

  echo "[AgriFlow]   -> base '${db_name}' / utilisateur '${db_user}'"

  psql -v ON_ERROR_STOP=1 --username "${POSTGRES_USER}" --dbname "${POSTGRES_DB}" <<-EOSQL
    CREATE USER ${db_user} WITH PASSWORD '${db_password}';
    CREATE DATABASE ${db_name} WITH OWNER = ${db_user} ENCODING = 'UTF8';

    -- Seul le proprietaire peut se connecter a cette base.
    REVOKE ALL ON DATABASE ${db_name} FROM PUBLIC;
    GRANT ALL PRIVILEGES ON DATABASE ${db_name} TO ${db_user};
EOSQL

  # Le schema public appartient a l'utilisateur du service : Flyway doit pouvoir
  # y creer ses objets, sans jamais disposer de droits sur une autre base.
  psql -v ON_ERROR_STOP=1 --username "${POSTGRES_USER}" --dbname "${db_name}" <<-EOSQL
    ALTER SCHEMA public OWNER TO ${db_user};
    REVOKE ALL ON SCHEMA public FROM PUBLIC;
    GRANT ALL ON SCHEMA public TO ${db_user};
EOSQL
}

creer_base_et_utilisateur "${ORGANIZATION_DB_NAME}" "${ORGANIZATION_DB_USER}" "${ORGANIZATION_DB_PASSWORD}"
creer_base_et_utilisateur "${FARM_DB_NAME}"         "${FARM_DB_USER}"         "${FARM_DB_PASSWORD}"
creer_base_et_utilisateur "${CRM_DB_NAME}"          "${CRM_DB_USER}"          "${CRM_DB_PASSWORD}"

# Keycloak est un systeme externe (ADR-0004) : il dispose de sa propre base et
# ne partage aucune donnee avec les services metier.
creer_base_et_utilisateur "${KEYCLOAK_DB_NAME}"     "${KEYCLOAK_DB_USER}"     "${KEYCLOAK_DB_PASSWORD}"

echo "[AgriFlow] Initialisation terminee : 4 bases isolees creees."
