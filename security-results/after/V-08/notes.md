# V-08 — Comptes de démonstration

- **Avant (v1)** : comptes de démo (alice/bob/admin) créés en dur avec des mots de passe
  en dur, actifs quel que soit le contexte.
- **Correction** (deux volets) :
  1. `DemoData` est annoté `@Profile("demo")` et lit les mots de passe depuis
     `DEMO_*_PASSWORD` → hors profil `demo`, aucun compte de démo n'est créé.
     Fichiers : `config/DemoData.java`, `resources/application-demo.yml`.
  2. `DemoAccountNeutralizer` (`@Profile("!demo")`, au démarrage) remplace le mot de passe
     des comptes de démo **déjà présents** dans une base par une valeur aléatoire jamais
     affichée — sans les supprimer. Fichiers : `config/DemoAccountNeutralizer.java`,
     `user/User.java` (ajout de `setPasswordHash`).
- **Après (v2)** :
  - Base **neuve** sans profil `demo` : aucun compte → `login admin` (ancien mdp) → **401**.
  - Base **actuelle** sans profil `demo`, après neutralisation : `admin`/`alice`/`bob` avec
    l'ancien mot de passe → **401** (voir `reponse.txt`).
  - Sous le profil `demo`, les comptes restent utilisables pour la démo locale.
- **Tests automatiques** : `DemoAccountNeutralizerTest` (le hash ne correspond plus à
  l'ancien mot de passe) et `V08DemoProfileTest` (hors `demo` : `DemoData` absent,
  `DemoAccountNeutralizer` présent).
