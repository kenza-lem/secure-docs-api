# V-13 — Messages d'erreur détaillés (pile Java, SQL)

- **Avant (v1)** : les erreurs renvoyaient la pile d'appels Java, le nom de la classe
  d'exception et parfois du SQL.
- **Correction** : `server.error.*` passé à `never`/`false` (message, exception,
  stacktrace, binding-errors). Fichier : `resources/application.yml`.
- **Après (v2)** : `GET /api/resources/999999` → **404** avec un corps générique
  (ni `trace`, ni `exception`, ni SQL — voir `reponse.txt`).
  Test automatique : `SecurityFixTests.errorResponsesHaveNoStackTrace`.
