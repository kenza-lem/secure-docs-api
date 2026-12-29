# V-23 — Validation des entrées

- **Avant / attendu** : les entrées doivent être validées (titre non vide, tailles bornées).
- **Correction / état** : `ResourceRequest` porte `@NotBlank` + `@Size(max=...)`, le
  contrôleur valide avec `@Valid`. Fichiers : `resource/ResourceRequest.java`,
  `resource/ResourceController.java` (déjà en place, vérifié en v2).
- **Après (v2)** : `POST /api/resources` avec un titre vide → **400** (voir `reponse.txt`).
  Test automatique : `SecurityFixTests.resourceValidationStillRejectsBadInput`.
