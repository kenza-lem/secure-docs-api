# V-15 — Absence de protection anti-clickjacking / CSP

- **Avant (v1)** : pas de `X-Frame-Options` ni de `frame-ancestors` ; page encadrable.
- **Correction** : `X-Frame-Options: DENY` et `Content-Security-Policy` avec
  `frame-ancestors 'none'` côté API ; côté frontend, en-têtes servis par Vite
  (`frame-ancestors 'none'`, `X-Frame-Options: DENY`). Fichiers :
  `config/SecurityConfig.java`, `frontend/vite.config.ts`, `frontend/index.html`.
- **Après (v2)** : réponses avec `X-Frame-Options: DENY` et CSP (voir `reponse.txt`,
  mêmes en-têtes que V-10). Test automatique : `SecurityFixTests.apiSendsSecurityHeaders`.
- **CSP du frontend — dev vs build** : la CSP de référence est **stricte**
  (`script-src 'self'`) et s'applique au **build de production** et à `vite preview`
  (en-tête HTTP + balise meta de `index.html`). Pour le **serveur de dev Vite uniquement**,
  le HMR / React Fast Refresh injectent un script en ligne (et de l'`eval`) qu'un
  `script-src 'self'` bloquerait — d'où une page blanche en `npm run dev`. La CSP est donc
  assouplie **seulement en dev** (`'unsafe-inline' 'unsafe-eval'` ajoutés à `script-src`,
  via `server.headers` et un plugin `apply: 'serve'` qui réécrit la balise meta). Le build
  ne passe pas par ce plugin : sa CSP reste stricte (vérifié : `dist/index.html` →
  `script-src 'self'`, en-tête `vite preview` → `script-src 'self'`). Fichier :
  `frontend/vite.config.ts`. Vérifié au navigateur : `npm run dev` **et** `vite preview`
  affichent l'application **sans erreur CSP**.
