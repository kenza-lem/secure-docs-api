# V-15 — Absence de protection anti-clickjacking / CSP

- **Avant (v1)** : pas de `X-Frame-Options` ni de `frame-ancestors` ; page encadrable.
- **Correction** : `X-Frame-Options: DENY` et `Content-Security-Policy` avec
  `frame-ancestors 'none'` côté API ; côté frontend, en-têtes servis par Vite
  (`frame-ancestors 'none'`, `X-Frame-Options: DENY`). Fichiers :
  `config/SecurityConfig.java`, `frontend/vite.config.ts`, `frontend/index.html`.
- **Après (v2)** : réponses avec `X-Frame-Options: DENY` et CSP (voir `reponse.txt`,
  mêmes en-têtes que V-10). Test automatique : `SecurityFixTests.apiSendsSecurityHeaders`.
