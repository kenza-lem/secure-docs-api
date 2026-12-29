# V-24 — Mots de passe trop courants acceptés

- **Avant (v1)** : un mot de passe très courant était accepté à l'inscription.
- **Correction** : liste de blocage publique `common-passwords.txt` chargée par
  `CommonPasswords` ; l'inscription renvoie **400** si le mot de passe y figure.
  Fichiers : `resources/common-passwords.txt`, `auth/CommonPasswords.java`,
  `auth/AuthController.java`.
- **Après (v2)** : inscription avec un mot de passe de la liste → **400** (voir `reponse.txt`).
  Test automatique : `SecurityFixTests.registerRejectsCommonPasswords`.
