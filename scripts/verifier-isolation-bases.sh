#!/usr/bin/env bash
# =============================================================================
# Verification de l'isolation des bases de donnees — AgriFlow ERP
#
# Controle automatiquement l'application des regles ADR-0001 et ADR-0007 :
#
#   1. Chaque service peut se connecter a SA propre base.
#   2. Chaque service NE PEUT PAS se connecter a la base d'un autre service.
#
# Le second point est le plus important : il verifie qu'une erreur de
# configuration ne permet pas a un service de lire les donnees d'un autre.
#
# Utilisation : make verifier-isolation   (infrastructure demarree requise)
# =============================================================================

set -euo pipefail

RACINE="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
COMPOSE_DIR="${RACINE}/platform/compose"

if [ ! -f "${RACINE}/.env" ]; then
  echo "ERREUR : fichier .env introuvable. Executez d'abord : cp .env.example .env"
  exit 1
fi

# shellcheck disable=SC1091
set -a; . "${RACINE}/.env"; set +a

compose() {
  docker compose --env-file "${RACINE}/.env" -f "${COMPOSE_DIR}/docker-compose.yml" "$@"
}

ECHECS=0
VERT="$(printf '\033[0;32m')"; ROUGE="$(printf '\033[0;31m')"; NEUTRE="$(printf '\033[0m')"

# Tente une connexion et compare le resultat a l'attendu.
tester_connexion() {
  local utilisateur="$1" mot_de_passe="$2" base="$3" attendu="$4" libelle="$5"

  if compose exec -T -e PGPASSWORD="${mot_de_passe}" postgres \
       psql -U "${utilisateur}" -d "${base}" -c "SELECT 1;" >/dev/null 2>&1; then
    resultat="autorise"
  else
    resultat="refuse"
  fi

  if [ "${resultat}" = "${attendu}" ]; then
    printf "  %sOK%s   %s (%s)\n" "${VERT}" "${NEUTRE}" "${libelle}" "${resultat}"
  else
    printf "  %sECHEC%s %s — attendu : %s, obtenu : %s\n" "${ROUGE}" "${NEUTRE}" "${libelle}" "${attendu}" "${resultat}"
    ECHECS=$((ECHECS + 1))
  fi
}

echo "Verification de l'isolation des bases de donnees"
echo ""
echo "1. Chaque service accede a sa propre base :"
tester_connexion "${ORGANIZATION_DB_USER}" "${ORGANIZATION_DB_PASSWORD}" "${ORGANIZATION_DB_NAME}" "autorise" "organization_user -> organization_db"
tester_connexion "${FARM_DB_USER}"         "${FARM_DB_PASSWORD}"         "${FARM_DB_NAME}"         "autorise" "farm_user -> farm_db"
tester_connexion "${CRM_DB_USER}"          "${CRM_DB_PASSWORD}"          "${CRM_DB_NAME}"          "autorise" "crm_user -> crm_db"

echo ""
echo "2. Aucun service n'accede a la base d'un autre service :"
tester_connexion "${ORGANIZATION_DB_USER}" "${ORGANIZATION_DB_PASSWORD}" "${FARM_DB_NAME}"         "refuse" "organization_user -> farm_db"
tester_connexion "${ORGANIZATION_DB_USER}" "${ORGANIZATION_DB_PASSWORD}" "${CRM_DB_NAME}"          "refuse" "organization_user -> crm_db"
tester_connexion "${FARM_DB_USER}"         "${FARM_DB_PASSWORD}"         "${ORGANIZATION_DB_NAME}" "refuse" "farm_user -> organization_db"
tester_connexion "${FARM_DB_USER}"         "${FARM_DB_PASSWORD}"         "${CRM_DB_NAME}"          "refuse" "farm_user -> crm_db"
tester_connexion "${CRM_DB_USER}"          "${CRM_DB_PASSWORD}"          "${ORGANIZATION_DB_NAME}" "refuse" "crm_user -> organization_db"
tester_connexion "${CRM_DB_USER}"          "${CRM_DB_PASSWORD}"          "${FARM_DB_NAME}"         "refuse" "crm_user -> farm_db"

echo ""
echo "3. Aucun service n'accede a la base de Keycloak :"
tester_connexion "${ORGANIZATION_DB_USER}" "${ORGANIZATION_DB_PASSWORD}" "${KEYCLOAK_DB_NAME}" "refuse" "organization_user -> keycloak_db"

echo ""
if [ "${ECHECS}" -eq 0 ]; then
  printf "%sIsolation verifiee : toutes les regles sont respectees.%s\n" "${VERT}" "${NEUTRE}"
  exit 0
fi

printf "%s%d verification(s) en echec : l'isolation des bases n'est PAS garantie.%s\n" "${ROUGE}" "${ECHECS}" "${NEUTRE}"
exit 1
