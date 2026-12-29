# ZAP — passage sur la v2 (après correction)

Cibles : `http://localhost:8082` (API) et `http://localhost:5173` (frontend), localhost
uniquement. Mêmes plans et mêmes réglages que le passage « avant » (Automation Framework,
import OpenAPI depuis `/v3/api-docs`, `activeScan` 10 min max, `threadPerHost: 2`). Profil
`demo` actif (donc `/v3/api-docs` servi). Les plans sont `plan-anonyme.yaml` et
`plan-authentifie.yaml`. Aucun jeton n'est écrit dans un fichier : pour le passage
authentifié, l'en-tête `Authorization` est injecté via la règle *replacer* de ZAP à partir
d'un jeton USER de démonstration gardé en mémoire. Rapports vérifiés : aucun jeton en clair.

L'import OpenAPI a réussi (10 URL ajoutées) dans les deux passages, donc l'API a bien été
énumérée et scannée activement (anonyme et authentifié).

## Passage anonyme — avant vs après

| Alerte | Avant (v1) | Après (v2) |
|---|---|---|
| Content Security Policy (CSP) Header Not Set | Medium | **résolu** (CSP présente) |
| Missing Anti-clickjacking Header | Medium | **résolu** (`X-Frame-Options: DENY` + `frame-ancestors 'none'`) |
| X-Content-Type-Options Header Missing | présent | **résolu** (`nosniff`) |
| CSP: Failure to Define Directive with No Fallback | — | Medium (qualité de la CSP) |
| CSP: style-src unsafe-inline | — | Medium (qualité de la CSP) |
| HTTP Only Site | déjà présent | déjà présent (cible locale en HTTP, sans TLS) |

Les trois manques d'en-têtes de la v1 (CSP absente, anti-clickjacking absent, `nosniff`
absent) sont corrigés. Les alertes CSP restantes sont des **remarques de durcissement** :
`style-src 'unsafe-inline'` est nécessaire au serveur de dev Vite/Tailwind, et « no fallback »
signale qu'on ne redéfinit pas chaque directive une par une. « HTTP Only Site » existait déjà
en v1 : elle vient du fait que la cible locale est servie en HTTP sans TLS (hors périmètre).

## Passage authentifié — avant vs après

- **Aucune alerte High/Medium sur l'API** après énumération complète + scan actif avec jeton
  USER : ZAP ne détecte ni injection ni erreur 500 sur les routes de l'API.
- Seule alerte Medium : **« HTTP Only Site »** (cible locale en HTTP, sans TLS) — pré-existante
  et hors périmètre.
- L'alerte « Spring Actuator Information Leak » vue lors d'un essai précédent (sans import
  OpenAPI) **n'apparaît plus** : le scan basé sur le contrat ne sonde pas `/actuator`.
  Rappel : seul `/actuator/health` est public (statut seul) ; `env`/`beans`/… → 401/404
  (vérifié dans `../V-12/`).

## Rappel (honnête)
Comme en v1, ZAP ne détecte pas tout seul le BOLA, l'injection SQL ni la force brute. Ces
points sont couverts par les tests automatiques `SecurityFixTests` et par les rejeux manuels
masqués dans `security-results/after/V-xx/`.

## Note technique (api-docs)
`/v3/api-docs` était injoignable lors d'un premier essai : le profil `demo` était activé via
le `.env` importé, ce qui chargeait la config du profil avec une précédence inversée (elle ne
pouvait pas réécrire `springdoc.*.enabled` de `application.yml`). Correctif : la réactivation
sous `demo` est désormais un **document de profil dans `application.yml`** (`on-profile: demo`)
et le profil est activé **au lancement** (`SPRING_PROFILES_ACTIVE=demo`), pas via le `.env`.
