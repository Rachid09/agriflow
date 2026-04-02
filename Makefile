# =============================================================================
# AgriFlow ERP — commandes de developpement
#
# `make aide` liste toutes les commandes disponibles.
#
# Choix de Make : disponible par defaut sur macOS et Linux, aucune installation
# supplementaire requise (voir ADR-0015).
# =============================================================================

SHELL := /bin/bash
.DEFAULT_GOAL := aide

RACINE      := $(shell pwd)
SERVICES    := $(RACINE)/services
WEB_ADMIN   := $(RACINE)/apps/web-admin
COMPOSE_DIR := $(RACINE)/platform/compose
ENV_FILE    := $(RACINE)/.env

COMPOSE := docker compose --env-file $(ENV_FILE) -f $(COMPOSE_DIR)/docker-compose.yml
MVNW    := $(SERVICES)/mvnw

LISTE_SERVICES := api-gateway organization-service farm-service crm-service

.PHONY: aide verifier-prerequis installer formater verifier-format lint tests tests-integration \
        construire verifier infra-demarrer dev-demarrer sante journaux arreter \
        nettoyer nettoyer-donnees verifier-isolation verifier-compose construire-images

# -----------------------------------------------------------------------------
aide: ## Affiche cette aide
	@echo ""
	@echo "AgriFlow ERP — commandes disponibles"
	@echo ""
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) \
		| awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-22s\033[0m %s\n", $$1, $$2}'
	@echo ""
	@echo "Demarrage rapide :"
	@echo "  1. cp .env.example .env"
	@echo "  2. make verifier-prerequis"
	@echo "  3. make installer"
	@echo "  4. make infra-demarrer"
	@echo "  5. make sante"
	@echo ""

# -----------------------------------------------------------------------------
# Prerequis et installation
# -----------------------------------------------------------------------------
verifier-prerequis: ## Verifie que les outils requis sont installes et operationnels
	@echo "Verification des prerequis..."
	@echo ""
	@erreurs=0; \
	if command -v java >/dev/null 2>&1; then \
		version=$$(java -version 2>&1 | head -1); \
		echo "  [OK]     Java          : $$version"; \
	else \
		echo "  [ABSENT] Java          : Java 21 (LTS) est requis"; erreurs=$$((erreurs+1)); \
	fi; \
	if command -v node >/dev/null 2>&1; then \
		echo "  [OK]     Node.js       : $$(node -v)"; \
	else \
		echo "  [ABSENT] Node.js       : Node 24 (LTS) est requis"; erreurs=$$((erreurs+1)); \
	fi; \
	if command -v npm >/dev/null 2>&1; then \
		echo "  [OK]     npm           : $$(npm -v)"; \
	else \
		echo "  [ABSENT] npm"; erreurs=$$((erreurs+1)); \
	fi; \
	if command -v docker >/dev/null 2>&1; then \
		echo "  [OK]     Docker        : $$(docker --version)"; \
		if docker info >/dev/null 2>&1; then \
			echo "  [OK]     Daemon Docker : actif"; \
		else \
			echo "  [ARRET]  Daemon Docker : demarrez Docker Desktop"; erreurs=$$((erreurs+1)); \
		fi; \
	else \
		echo "  [ABSENT] Docker"; erreurs=$$((erreurs+1)); \
	fi; \
	if docker compose version >/dev/null 2>&1; then \
		echo "  [OK]     Docker Compose: $$(docker compose version --short 2>/dev/null)"; \
	else \
		echo "  [ABSENT] Docker Compose (plugin v2)"; erreurs=$$((erreurs+1)); \
	fi; \
	if [ -f "$(ENV_FILE)" ]; then \
		echo "  [OK]     Fichier .env  : present"; \
	else \
		echo "  [ABSENT] Fichier .env  : executez 'cp .env.example .env'"; erreurs=$$((erreurs+1)); \
	fi; \
	espace=$$(df -m "$(RACINE)" | tail -1 | awk '{print $$4}'); \
	if [ "$$espace" -gt 5000 ]; then \
		echo "  [OK]     Espace disque : $$espace Mo disponibles"; \
	else \
		echo "  [ALERTE] Espace disque : $$espace Mo — au moins 5000 Mo recommandes"; \
	fi; \
	echo ""; \
	if [ "$$erreurs" -gt 0 ]; then \
		echo "$$erreurs prerequis manquant(s)."; exit 1; \
	fi; \
	echo "Tous les prerequis sont satisfaits."

installer: ## Installe les dependances (Java et Node)
	@echo "Installation des dependances Java..."
	@for service in $(LISTE_SERVICES); do \
		echo "  -> $$service"; \
		(cd $(SERVICES)/$$service && $(MVNW) -B -q dependency:go-offline) || exit 1; \
	done
	@echo "Installation des dependances Node..."
	@cd $(WEB_ADMIN) && npm ci
	@echo "Installation terminee."

# -----------------------------------------------------------------------------
# Qualite de code
# -----------------------------------------------------------------------------
formater: ## Applique le formatage automatique (Java et frontend)
	@echo "Formatage du code Java..."
	@for service in $(LISTE_SERVICES); do \
		(cd $(SERVICES)/$$service && $(MVNW) -B -q spotless:apply) || exit 1; \
	done
	@echo "Formatage du frontend..."
	@cd $(WEB_ADMIN) && npm run format
	@echo "Formatage applique."

verifier-format: ## Verifie le formatage sans modifier les fichiers
	@echo "Verification du formatage Java..."
	@for service in $(LISTE_SERVICES); do \
		(cd $(SERVICES)/$$service && $(MVNW) -B -q spotless:check) || exit 1; \
	done
	@echo "Verification du formatage frontend..."
	@cd $(WEB_ADMIN) && npm run format:check
	@echo "Formatage conforme."

lint: ## Analyse statique du frontend et verification des types
	@cd $(WEB_ADMIN) && npm run lint && npm run type-check
	@echo "Analyse statique terminee."

# -----------------------------------------------------------------------------
# Tests
# -----------------------------------------------------------------------------
tests: ## Execute les tests unitaires (aucune infrastructure requise)
	@echo "Tests unitaires des services Java..."
	@for service in $(LISTE_SERVICES); do \
		echo "  -> $$service"; \
		(cd $(SERVICES)/$$service && $(MVNW) -B test) || exit 1; \
	done
	@echo "Tests unitaires du frontend..."
	@cd $(WEB_ADMIN) && npm run test:unit
	@echo "Tests unitaires termines."

tests-integration: ## Execute les tests d'integration (Docker requis)
	@echo "Tests d'integration (Docker requis)..."
	@for service in organization-service farm-service crm-service; do \
		echo "  -> $$service"; \
		(cd $(SERVICES)/$$service && $(MVNW) -B verify -Pintegration) || exit 1; \
	done
	@echo "Tests d'integration termines."

# -----------------------------------------------------------------------------
# Construction
# -----------------------------------------------------------------------------
construire: ## Construit tous les projets (sans les images Docker)
	@echo "Construction des services Java..."
	@for service in $(LISTE_SERVICES); do \
		echo "  -> $$service"; \
		(cd $(SERVICES)/$$service && $(MVNW) -B -DskipTests package) || exit 1; \
	done
	@echo "Construction du frontend..."
	@cd $(WEB_ADMIN) && npm run build
	@echo "Construction terminee."

construire-images: ## Construit les images Docker de tous les composants
	@echo "Construction des images Docker..."
	@for service in $(LISTE_SERVICES); do \
		echo "  -> agriflow/$$service"; \
		docker build -f $(SERVICES)/$$service/Dockerfile -t agriflow/$$service:0.1.0-SNAPSHOT $(SERVICES) || exit 1; \
	done
	@echo "  -> agriflow/web-admin"
	@set -a; . $(ENV_FILE); set +a; \
	docker build \
		--build-arg VITE_API_GATEWAY_URL="$$VITE_API_GATEWAY_URL" \
		--build-arg VITE_KEYCLOAK_URL="$$VITE_KEYCLOAK_URL" \
		--build-arg VITE_KEYCLOAK_REALM="$$VITE_KEYCLOAK_REALM" \
		--build-arg VITE_KEYCLOAK_CLIENT_ID="$$VITE_KEYCLOAK_CLIENT_ID" \
		-t agriflow/web-admin:0.1.0-SNAPSHOT $(WEB_ADMIN)
	@echo "Images construites."

verifier: verifier-format lint tests verifier-compose ## Execute toutes les validations (equivalent CI)
	@echo ""
	@echo "Toutes les validations sont passees."

verifier-compose: ## Valide la syntaxe des fichiers Docker Compose
	@$(COMPOSE) config --quiet && echo "Syntaxe Docker Compose valide."

# -----------------------------------------------------------------------------
# Environnement local
# -----------------------------------------------------------------------------
infra-demarrer: ## Demarre l'infrastructure (PostgreSQL, Keycloak, Kafka, Kafka UI)
	@if [ ! -f "$(ENV_FILE)" ]; then echo "Fichier .env absent. Executez : cp .env.example .env"; exit 1; fi
	@$(COMPOSE) --profile infra up -d
	@echo ""
	@echo "Infrastructure demarree. Verifiez son etat avec : make sante"

dev-demarrer: ## Demarre l'environnement complet (infrastructure + applications)
	@if [ ! -f "$(ENV_FILE)" ]; then echo "Fichier .env absent. Executez : cp .env.example .env"; exit 1; fi
	@$(COMPOSE) --profile infra --profile backend --profile frontend up -d
	@echo ""
	@echo "Environnement complet demarre. Verifiez son etat avec : make sante"

sante: ## Verifie la disponibilite de tous les composants
	@bash $(RACINE)/scripts/verifier-sante.sh

verifier-isolation: ## Verifie l'isolation des bases de donnees (ADR-0001)
	@bash $(RACINE)/scripts/verifier-isolation-bases.sh

journaux: ## Affiche les journaux de l'environnement local (Ctrl+C pour quitter)
	@$(COMPOSE) --profile infra --profile backend --profile frontend logs -f --tail=100

arreter: ## Arrete l'environnement local en conservant les donnees
	@$(COMPOSE) --profile infra --profile backend --profile frontend down
	@echo "Environnement arrete. Les donnees sont conservees."

# -----------------------------------------------------------------------------
# Nettoyage
# -----------------------------------------------------------------------------
nettoyer: ## Supprime les artefacts de construction (ne touche pas aux donnees)
	@echo "Suppression des artefacts de construction..."
	@for service in $(LISTE_SERVICES); do \
		rm -rf $(SERVICES)/$$service/target; \
	done
	@rm -rf $(WEB_ADMIN)/dist $(WEB_ADMIN)/.vite $(WEB_ADMIN)/coverage
	@echo "Artefacts supprimes. Les donnees locales sont intactes."

nettoyer-donnees: ## DESTRUCTIF — supprime les volumes et toutes les donnees locales
	@echo ""
	@echo "  ATTENTION : operation DESTRUCTIVE"
	@echo ""
	@echo "  Seront definitivement supprimes :"
	@echo "    - le volume PostgreSQL (bases, utilisateurs, donnees)"
	@echo "    - le volume Kafka (topics et messages)"
	@echo "    - les utilisateurs et configurations Keycloak"
	@echo ""
	@read -p "  Tapez 'supprimer' pour confirmer : " reponse; \
	if [ "$$reponse" = "supprimer" ]; then \
		$(COMPOSE) --profile infra --profile backend --profile frontend down -v; \
		echo "Donnees locales supprimees. Elles seront recreees au prochain 'make infra-demarrer'."; \
	else \
		echo "Operation annulee. Aucune donnee n'a ete supprimee."; \
	fi
