# V-01 — Lecture d'un document d'autrui (BOLA / IDOR)

- **Avant (v1)** : un USER pouvait lire le document d'un autre. `GET /api/resources/3`
  avec le jeton d'alice renvoyait **200** et le contenu du document de bob.
- **Correction** : `ResourceService.find(id, userId, admin)` renvoie **404** si le
  demandeur n'est ni propriétaire ni ADMIN ; le contrôleur transmet `userId(jwt)` et
  `isAdmin(jwt)`. Fichiers : `resource/ResourceService.java`, `resource/ResourceController.java`.
- **Après (v2)** : `GET /api/resources/3` (jeton alice) → **404** (voir `reponse.txt`).
  Test automatique : `SecurityFixTests.userCannotReachAnotherUsersDocument`.
