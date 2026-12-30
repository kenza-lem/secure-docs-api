# V-05 — Clé JWT en dur / jeton forgé accepté

- **Avant (v1)** : la clé de signature était en dur dans le dépôt ; un jeton forgé avec
  cette clé divulguée était accepté.
- **Correction** : la clé est lue depuis l'environnement (`JWT_SECRET`, ≥ 32 octets) et
  l'application refuse de démarrer sinon. Fichiers : `config/JwtConfig.java`,
  `resources/application.yml`, `.env.example` (valeur réelle dans `.env`, non versionné).
- **Après (v2)** : un jeton signé avec l'ancienne clé v1 → **401**.
  Test automatique : `SecurityFixTests.tokenSignedWithOldKeyIsRejected`.
