# V-12 — Actuator et Swagger exposés

- **Avant (v1)** : tous les endpoints Actuator publics (`include: "*"`) et Swagger exposé.
- **Correction** : `management` n'expose que `health` ; `/actuator/**` (hors health)
  exige une authentification ; `springdoc`/Swagger désactivés par défaut, activés seulement
  sous le profil `demo`. Fichiers : `resources/application.yml`,
  `resources/application-demo.yml`, `config/SecurityConfig.java`.
- **Après (v2)** : `/actuator/health` **200** (sans détail), `/actuator/env` **401**.
  Test automatique : `SecurityFixTests.actuatorExposesOnlyHealth`.
