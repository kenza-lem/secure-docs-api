# V-08 — Comptes de démonstration toujours présents

- **Avant (v1)** : les comptes de démo et leurs mots de passe étaient créés en dur, quel
  que soit le profil.
- **Correction** : `DemoData` est annoté `@Profile("demo")` et lit les mots de passe depuis
  `DEMO_ALICE_PASSWORD` / `DEMO_BOB_PASSWORD` / `DEMO_ADMIN_PASSWORD`.
  Fichiers : `config/DemoData.java`, `resources/application-demo.yml`.
- **Après (v2)** : hors du profil `demo`, le bean `DemoData` n'est pas chargé (donc aucun
  compte de démo). Preuve ici : l'API tourne sous le profil `demo` (health **200**) et les
  mots de passe viennent de l'environnement. Test automatique : `V08DemoProfileTest`.
