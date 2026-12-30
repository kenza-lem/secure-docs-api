# V-10 — En-têtes de sécurité désactivés

- **Avant (v1)** : `headers.disable()` ; aucune en-tête de sécurité n'était envoyée.
- **Correction** : en-têtes réactivés (nosniff, X-Frame-Options DENY, Cache-Control
  no-store) + `Content-Security-Policy` stricte côté API ; côté frontend, en-têtes servis
  par Vite + balise CSP de repli. Fichiers : `config/SecurityConfig.java`,
  `frontend/vite.config.ts`, `frontend/index.html`.
- **Après (v2)** : réponses avec `X-Content-Type-Options`, `X-Frame-Options`,
  `Content-Security-Policy`, `Cache-Control: no-store` (voir `reponse.txt`).
  Test automatique : `SecurityFixTests.apiSendsSecurityHeaders`.
