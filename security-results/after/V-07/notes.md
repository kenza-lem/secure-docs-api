# V-07 — Pas de limitation des tentatives de connexion

- **Avant (v1)** : nombre illimité d'essais de connexion (force brute possible).
- **Correction** : `LoginRateLimiter` compte les échecs par compte ; au-delà du seuil
  (`login.max-failures=5` sur `login.window=PT5M`) la connexion répond **429** ; le
  compteur est remis à zéro après un succès. Fichiers : `auth/LoginRateLimiter.java`,
  `auth/AuthController.java`, `resources/application.yml`.
- **Après (v2)** : 5 essais → **401**, 6e essai → **429** (voir `reponse.txt`).
  Test automatique : `SecurityFixTests.loginIsRateLimited`.
