# Semgrep — analyse statique du backend (après correction)

- **Version :** Semgrep 1.189.0 (image Docker officielle `semgrep/semgrep:1.189.0`) — identique au passage « avant ».
- **Règles :** `p/java`, `p/security-audit`, `p/secrets`, `p/owasp-top-ten` (154 règles) — identiques.
- **Périmètre :** `backend/`, 33 fichiers suivis par Git (27 en v1 + 6 nouveaux fichiers v2 :
  `CommonPasswords`, `LoginRateLimiter`, `RegisterResponse`, `TokenDenylist`,
  `application-demo.yml`, `common-passwords.txt`). `target/` exclu.
- **Résultat :** **0 alerte** (0 bloquante), 0 erreur d'analyse.

## Avant vs après

| N° | Règle | Emplacement (v1) | Avant | Après |
|---|---|---|---|---|
| 1 | `formatted-sql-string` (CWE-89) | `ResourceService.java:42` | ERROR | **résolu** — recherche paramétrée (V-04) |
| 2 | `spring-actuator-fully-enabled-yaml` (CWE-200) | `application.yml:26` | WARNING | **résolu** — Actuator limité à `health` (V-12) |

Les deux alertes de la v1 ont disparu après correction, sans nouvelle alerte introduite.

## Rappel (déjà noté en v1)
Avec ces règles, Semgrep ne signale pas les défauts de contrôle d'accès (V-01/02/03), la clé
en dur (V-05) ni l'absence d'expiration (V-06) : ces points sont vérifiés par les tests
automatiques `SecurityFixTests` et les rejeux `security-results/after/V-xx/`.

## Preuves
- `rapport.txt` (lisible) et `rapport.json` (complet).
