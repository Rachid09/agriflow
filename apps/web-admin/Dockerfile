# =============================================================================
# web-admin — image applicative
#
# Construction multi-etapes : Node n'est present que pour la construction.
# L'image finale ne contient que des fichiers statiques servis par nginx.
#
# IMPORTANT : les variables VITE_ sont figees AU MOMENT DE LA CONSTRUCTION
# (elles sont integrees au bundle). Une image construite pour un environnement
# ne peut donc pas etre reutilisee telle quelle dans un autre.
# =============================================================================

# ---------- Etape 1 : construction ----------
FROM node:24-alpine AS build

WORKDIR /build

# Les manifestes sont copies en premier : la couche d'installation reste en
# cache tant que les dependances ne changent pas.
COPY package.json package-lock.json ./

# `npm ci` installe exactement les versions du lockfile, contrairement a
# `npm install` qui peut les faire evoluer.
RUN npm ci

COPY . .

ARG VITE_API_GATEWAY_URL
ARG VITE_KEYCLOAK_URL
ARG VITE_KEYCLOAK_REALM
ARG VITE_KEYCLOAK_CLIENT_ID

ENV VITE_API_GATEWAY_URL=${VITE_API_GATEWAY_URL} \
    VITE_KEYCLOAK_URL=${VITE_KEYCLOAK_URL} \
    VITE_KEYCLOAK_REALM=${VITE_KEYCLOAK_REALM} \
    VITE_KEYCLOAK_CLIENT_ID=${VITE_KEYCLOAK_CLIENT_ID}

RUN npm run build-only

# ---------- Etape 2 : service des fichiers statiques ----------
FROM nginx:1.29-alpine AS runtime

# nginx ecoute sur 8080 : un port non privilegie permet une execution non-root.
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist /usr/share/nginx/html

# En execution non-root, nginx ne peut pas ecrire son fichier de PID dans /run.
# La directive `pid` etant globale, elle est redirigee vers /tmp directement
# dans la configuration principale.
RUN sed -i 's|^pid .*|pid /tmp/nginx.pid;|' /etc/nginx/nginx.conf \
    && chown -R nginx:nginx /usr/share/nginx/html /var/cache/nginx

USER nginx

EXPOSE 8080

HEALTHCHECK --interval=15s --timeout=3s --start-period=10s --retries=3 \
    CMD wget --quiet --tries=1 --spider http://localhost:8080/ || exit 1

CMD ["nginx", "-g", "daemon off;"]
