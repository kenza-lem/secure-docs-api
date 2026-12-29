# V-03 — Routes d'administration accessibles à tous

- **Avant (v1)** : `GET /api/admin/users` répondait **200** à n'importe quel USER.
- **Correction** : `SecurityConfig` protège `/api/admin/**` par `hasRole("ADMIN")` et le
  `JwtAuthenticationConverter` mappe le claim `role` vers l'autorité `ROLE_*`.
  Fichier : `config/SecurityConfig.java`.
- **Après (v2)** : jeton USER → **403**, jeton ADMIN → **200**.
  Test automatique : `SecurityFixTests.onlyAdminCanListUsers`.
