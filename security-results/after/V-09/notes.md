# V-09 — Énumération des comptes à l'inscription

- **Avant (v1)** : réinscrire un e-mail existant renvoyait **409**, ce qui révélait les
  comptes existants.
- **Correction** : l'inscription renvoie toujours la **même** réponse (`RegisterResponse`
  avec le seul e-mail), et le hachage est calculé systématiquement (temps constant).
  Fichiers : `auth/AuthController.java`, `auth/RegisterResponse.java`.
- **Après (v2)** : nouvel e-mail, même e-mail répété et e-mail existant renvoient tous
  **201** avec le même corps (voir `reponse.txt`).
  Test automatique : `SecurityFixTests.registerDoesNotRevealWhetherEmailExists`.
