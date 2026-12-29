# V-02 — Modification / suppression d'un document d'autrui (BOLA)

- **Avant (v1)** : `PUT`/`DELETE /api/resources/3` avec le jeton d'alice modifiait puis
  supprimait le document de bob (**200 / 204**).
- **Correction** : même contrôle de propriété que V-01 avant toute écriture/suppression.
  Fichiers : `resource/ResourceService.java`, `resource/ResourceController.java`.
- **Après (v2)** : `PUT` → **404**, `DELETE` → **404** ; le document de bob est intact.
  Test automatique : `SecurityFixTests.userCannotReachAnotherUsersDocument`.
