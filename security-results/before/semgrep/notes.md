# Semgrep : analyse statique du backend

- **Version :** Semgrep 1.189.0 (image Docker officielle)
- **Règles :** `p/java`, `p/security-audit`, `p/secrets`, `p/owasp-top-ten`
- **Périmètre :** `backend/`, 27 fichiers suivis par Git, 154 règles, aucune erreur d'analyse
- **Résultat :** 2 alertes

| N° | Règle | Emplacement | Niveau | Classement | Vérification |
|---|---|---|---|---|---|
| 1 | `formatted-sql-string` (CWE-89) | `ResourceService.java:42` | ERROR | **Vrai problème** | V-04 : une apostrophe donne une erreur 500 |
| 2 | `spring-actuator-fully-enabled-yaml` (CWE-200) | `application.yml:26` | WARNING | **Vrai problème** | `GET /actuator/env` sans jeton : HTTP 200 (test complet : V-12) |

Aucun faux positif parmi ces 2 alertes.

## Ce que Semgrep n'a pas signalé
Avec ces règles, l'outil n'a pas signalé des problèmes confirmés à la main :
- V-01, V-02 et V-03 : contrôle d'accès absent ;
- V-05 : clé des jetons en dur dans `JwtConfig.java` ;
- V-06 : jeton sans expiration.

Les tests automatiques ne remplacent donc pas les tests manuels.

## Correction proposée
- Alerte 1 : requête paramétrée.
- Alerte 2 : n'exposer que `health` et protéger les autres endpoints Actuator.

## Résultat après correction
_À remplir plus tard : relancer la même analyse._

## Preuves
- `rapport.txt` (lisible) et `rapport.json` (complet)
