# ZAP — passage sur la v2 (après correction)

Cibles : `http://localhost:8082` (API) et `http://localhost:5173` (frontend), localhost
uniquement. Mêmes plans et mêmes réglages que le passage « avant » (Automation Framework,
`activeScan` 10 min max, `threadPerHost: 2`). Les plans sont `plan-anonyme.yaml` et
`plan-authentifie.yaml`. Aucun jeton n'est écrit dans un fichier : pour le passage
authentifié, l'en-tête `Authorization` est injecté au lancement via la règle *replacer*
de ZAP, à partir d'un jeton USER de démonstration gardé en mémoire. Les rapports ont été
vérifiés : aucun jeton en clair.

## Passage anonyme — avant vs après

| Alerte | Avant (v1) | Après (v2) |
|---|---|---|
| Content Security Policy (CSP) Header Not Set | Medium | **résolu** (CSP présente) |
| Missing Anti-clickjacking Header | Medium | **résolu** (`X-Frame-Options: DENY` + `frame-ancestors 'none'`) |
| X-Content-Type-Options Header Missing | présent | **résolu** (`nosniff`) |
| CSP: Failure to Define Directive with No Fallback | — | Low/Medium (qualité de la CSP) |
| CSP: style-src unsafe-inline | — | Low/Medium (qualité de la CSP) |

Les trois manques d'en-têtes de la v1 (CSP absente, anti-clickjacking absent, `nosniff`
absent) sont corrigés. Les alertes restantes sont des **remarques de durcissement** de la
CSP du frontend : `style-src 'unsafe-inline'` est nécessaire au serveur de dev Vite/Tailwind
(styles injectés), et « no fallback » signale qu'on ne redéfinit pas toutes les directives
une par une. Ce ne sont plus des « en-têtes manquants ».

## Passage authentifié — avant vs après

- La seule alerte Medium après correction est **« Spring Actuator Information Leak »**, et
  elle pointe uniquement vers `GET /actuator/health`, qui ne renvoie que
  `{"groups":["liveness","readiness"],"status":"UP"}`. Les endpoints sensibles
  (`/actuator/env`, `/beans`, `/mappings`, `/configprops`, `/loggers`) renvoient **404**
  même avec un jeton valide, et `/actuator` (racine) renvoie **401** en anonyme : aucune
  configuration n'est exposée (cf. correction V-12). La règle ZAP se déclenche sur la simple
  présence de `/actuator/health`, nécessaire aux sondes de disponibilité.

## Limite (honnête) de ce passage ZAP

`/v3/api-docs` n'est pas servi sur la v2 (incompatibilité springdoc avec Spring Boot 4.2.1,
constatée aussi côté stack ; de plus la doc est de toute façon désactivée hors profil, V-12).
ZAP n'a donc pas pu importer la spécification OpenAPI et n'a pas énuméré automatiquement les
routes de l'API — comme déjà noté pour le passage « avant », ZAP ne détecte pas tout seul le
BOLA, l'injection SQL ni la force brute. Ces points sont couverts par les tests automatiques
`SecurityFixTests` et par les rejeux manuels masqués dans `security-results/after/V-xx/`.
