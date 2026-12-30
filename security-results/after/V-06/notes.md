# V-06 — Jeton sans expiration / non révocable

- **Avant (v1)** : le jeton n'avait ni expiration ni révocation ; il restait valable après
  déconnexion.
- **Correction** : `TokenService` ajoute `jti` et `exp` (TTL `PT30M`) ; `TokenDenylist`
  stocke les `jti` révoqués ; `JwtConfig` ajoute un validateur `notRevoked` ;
  `POST /api/auth/logout` révoque le jeton. Fichiers : `auth/TokenService.java`,
  `auth/TokenDenylist.java`, `auth/AuthController.java`, `config/JwtConfig.java`.
- **Après (v2)** : avant déconnexion **200**, `logout` **204**, réutilisation du même
  jeton **401**. Test automatique : `SecurityFixTests.tokenHasExpiryAndIsRejectedAfterLogout`.
