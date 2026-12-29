# V-11 — CORS permissif (toutes origines, avec credentials)

- **Avant (v1)** : `allowedOriginPatterns("*")` avec `allowCredentials(true)`.
- **Correction** : origine limitée à `http://localhost:5173`, méthodes et en-têtes
  restreints. Fichier : `config/SecurityConfig.java`.
- **Après (v2)** : préflight depuis `http://evil.example` → **aucune** en-tête
  `Access-Control-Allow-Origin` ; depuis `http://localhost:5173` → origine autorisée
  (voir `reponse.txt`). Test automatique : `SecurityFixTests.corsAllowsOnlyTheFrontendOrigin`.
