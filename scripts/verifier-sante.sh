#!/usr/bin/env bash
# =============================================================================
# Verification de l'etat des composants AgriFlow — developpement local
#
# Un composant arrete est signale comme indisponible sans faire echouer le
# script : il est normal de ne demarrer qu'une partie de l'environnement.
# Le script echoue uniquement si un composant demarre repond incorrectement.
#
# Utilisation : make sante
# =============================================================================

set -uo pipefail

RACINE="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

if [ ! -f "${RACINE}/.env" ]; then
  echo "ERREUR : fichier .env introuvable. Executez d'abord : cp .env.example .env"
  exit 1
fi

# shellcheck disable=SC1091
set -a; . "${RACINE}/.env"; set +a

VERT="$(printf '\033[0;32m')"; ROUGE="$(printf '\033[0;31m')"
GRIS="$(printf '\033[0;90m')"; NEUTRE="$(printf '\033[0m')"

DELAI=5
INDISPONIBLES=0

# Verifie un endpoint HTTP et affiche son etat.
verifier_http() {
  local libelle="$1" url="$2" attendu="${3:-200}"
  local code
  # `tail -1` isole le dernier code : en cas de redirection suivie, curl en
  # concatene plusieurs (par exemple "302200").
  code=$(curl -s -o /dev/null -w "%{http_code}\n" --max-time "${DELAI}" "${url}" 2>/dev/null | tail -1)
  code="${code:-000}"

  if [ "${code}" = "${attendu}" ]; then
    printf "  %sOK%s            %-22s %s\n" "${VERT}" "${NEUTRE}" "${libelle}" "${url}"
  elif [ "${code}" = "000" ]; then
    printf "  %sINDISPONIBLE%s  %-22s %s\n" "${GRIS}" "${NEUTRE}" "${libelle}" "${GRIS}non demarre${NEUTRE}"
    INDISPONIBLES=$((INDISPONIBLES + 1))
  else
    printf "  %sANOMALIE%s      %-22s HTTP %s (attendu : %s)\n" "${ROUGE}" "${NEUTRE}" "${libelle}" "${code}" "${attendu}"
    INDISPONIBLES=$((INDISPONIBLES + 1))
  fi
}

# Verifie un composant via une commande plutot qu'un appel HTTP.
verifier_commande() {
  local libelle="$1" description="$2"; shift 2

  if "$@" >/dev/null 2>&1; then
    printf "  %sOK%s            %-22s %s\n" "${VERT}" "${NEUTRE}" "${libelle}" "${description}"
  else
    printf "  %sINDISPONIBLE%s  %-22s %s\n" "${GRIS}" "${NEUTRE}" "${libelle}" "${GRIS}non demarre${NEUTRE}"
    INDISPONIBLES=$((INDISPONIBLES + 1))
  fi
}

echo ""
echo "Etat des composants AgriFlow"
echo ""
echo "Infrastructure :"

verifier_commande "PostgreSQL" "port ${POSTGRES_HOST_PORT}" \
  docker compose --env-file "${RACINE}/.env" -f "${RACINE}/platform/compose/docker-compose.yml" \
  exec -T postgres pg_isready -U "${POSTGRES_SUPERUSER}"

verifier_http "Keycloak" "http://localhost:${KEYCLOAK_HOST_PORT}/realms/${KEYCLOAK_REALM}"

verifier_commande "Kafka" "port ${KAFKA_HOST_PORT}" \
  docker compose --env-file "${RACINE}/.env" -f "${RACINE}/platform/compose/docker-compose.yml" \
  exec -T kafka /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server localhost:9092

verifier_http "Kafka UI" "http://localhost:${KAFKA_UI_HOST_PORT}/"

echo ""
echo "Applications :"
verifier_http "api-gateway"          "http://localhost:${API_GATEWAY_PORT}/actuator/health"
verifier_http "organization-service" "http://localhost:${ORGANIZATION_SERVICE_PORT}/actuator/health"
verifier_http "farm-service"         "http://localhost:${FARM_SERVICE_PORT}/actuator/health"
verifier_http "crm-service"          "http://localhost:${CRM_SERVICE_PORT}/actuator/health"
verifier_http "web-admin"            "http://localhost:${WEB_ADMIN_PORT}/"

echo ""
if [ "${INDISPONIBLES}" -eq 0 ]; then
  printf "%sTous les composants repondent.%s\n" "${VERT}" "${NEUTRE}"
else
  printf "%s%d composant(s) non demarre(s) ou en anomalie.%s\n" "${GRIS}" "${INDISPONIBLES}" "${NEUTRE}"
  echo "Ceci est normal si vous n'avez demarre qu'une partie de l'environnement."
  echo "  make infra-demarrer  -> infrastructure seule"
  echo "  make dev-demarrer    -> environnement complet"
fi
echo ""
