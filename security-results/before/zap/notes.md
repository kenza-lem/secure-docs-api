# OWASP ZAP - SecureDocs v1 (avant correction)

J'ai lancé ZAP en ligne de commande avec l'Automation Framework, sur localhost
seulement. J'ai fait deux passages sur l'API.

## Ce que j'ai lancé

- Passage anonyme : import de `/v3/api-docs`, spider du frontend (5173), attente du
  scan passif, scan actif de l'API (8082), rapport HTML.
  Plan : `plan-anonyme.yaml`. Rapport : `rapport-anonyme.html`.
- Passage authentifié : même plan sur l'API, avec le jeton du compte USER de démo
  (alice). Le jeton n'est écrit dans aucun fichier du dépôt : je l'ai injecté au
  lancement par la règle « replacer » de ZAP, à partir de la variable
  d'environnement `ZAP_AUTH_HEADER_VALUE` (en-tête `Authorization`).
  Plan : `plan-authentifie.yaml`. Rapport : `rapport-authentifie.html`.
- J'ai exclu `/actuator/shutdown` et `/actuator/heapdump` des deux scans.
- J'ai sauvegardé la base avec `pg_dump` hors du dépôt avant le scan actif, car il
  modifie les données.

J'ai vérifié que les deux rapports HTML ne contiennent aucun jeton ni mot de passe
(0 occurrence de `eyJ...` et des mots de passe de démo).

## Résumé des alertes

| Passage | High | Medium | Low | Info |
|---|---|---|---|---|
| Anonyme (`resume-anonyme.png`) | 0 | 3 | 1 | 3 |
| Authentifié (`resume-authentifie.png`) | 0 | 0 | 1 | 1 |

Le scan actif authentifié a bien été appliqué avec le jeton : il a créé des
documents de test au nom d'alice (payloads de traversée de chemin visibles dans la
liste, ex. `/etc/passwd`, `WEB-INF/web.xml`). Malgré cela, ZAP n'a levé aucune
alerte High/Medium sur l'API.

## Vérification manuelle des alertes High et Medium

Aucune alerte High. Je vérifie les 3 Medium (et j'ajoute la Low des en-têtes, qui
relève du même test V-15).

| Alerte | Risque | Endpoint | Vérification sur localhost | Conclusion | Lien |
|---|---|---|---|---|---|
| Content Security Policy (CSP) Header Not Set | Medium | http://localhost:5173 et 8082 | `curl -D-` : aucun en-tête `Content-Security-Policy` | Confirmée | V-10, V-15 (ASVS V3.4.3) |
| Missing Anti-clickjacking Header | Medium | http://localhost:5173 | `curl -D-` : ni `X-Frame-Options` ni `frame-ancestors` (0 occurrence) | Confirmée | V-15 (ASVS V3.4.6) |
| HTTP Only Site | Medium | http://localhost:8082 et 5173 | le service répond en `http://`, aucun TLS ni `Strict-Transport-Security` | Confirmée ; risque accepté en usage local | T-19 / V-19 (ASVS V12.2.1) |
| X-Content-Type-Options Header Missing | Low | http://localhost:8082 et 5173 | `curl -D-` : en-tête `nosniff` absent | Confirmée | V-15 (ASVS V3.4.4) |

Captures : `medium-01-csp.png`, `medium-02-http-only.png`, `medium-03-clickjacking.png`.

## Alertes Informational (non détaillées)

Modern Web Application, Information Disclosure - Suspicious Comments, User Agent
Fuzzer, Authentication Request Identified. Je les note, sans les traiter comme des
failles.

## Limite de ZAP ici (important)

Le scan actif n'a pas retrouvé tout seul les failles principales déjà prouvées à la
main. V-01 à V-06 sont les tests de Kenza (membre 1), pas les miens ; je les cite
seulement pour situer ce que ZAP rate :

- Injection SQL sur `q` (V-04, Kenza) : non levée, alors que le paramètre est dans l'OpenAPI.
- IDOR/BOLA en lecture et écriture (V-01, V-02, Kenza) : non levées (logique métier,
  hors heuristiques du scan actif).
- Force brute et compte de démo (V-07, V-08, mes tests) : hors du périmètre du scan actif.

Conclusion : sur ce projet, ZAP confirme surtout des problèmes de configuration et
d'en-têtes. Les failles d'accès, d'injection et d'authentification restent prouvées
par les tests manuels Burp : V-01, V-02, V-04 côté Kenza, V-07, V-08 de mon côté.

## Effet sur les données

Le scan actif a créé des documents de test et a pu en modifier ou en supprimer.
C'est attendu. La base d'avant scan est sauvegardée hors du dépôt
(`pg_dump`), pour pouvoir revenir à l'état de démo si besoin.
