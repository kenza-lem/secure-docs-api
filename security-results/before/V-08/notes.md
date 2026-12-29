# V-08 : compte administrateur de démonstration

- **Catégorie OWASP :** A07:2021 Identification and Authentication Failures (ASVS V6.3.2)
- **Endpoint :** `POST /api/auth/login`, `GET /api/admin/users`
- **Compte utilisé :** `admin@example.test`
- **Étapes :** mot de passe lu dans `config/DemoData.java`, connexion, puis liste des utilisateurs.
- **Résultat obtenu :** `200` avec un jeton ADMIN, puis `200` avec la liste des comptes.
- **Conclusion :** confirmée.
- **Impact et gravité :** rôle ADMIN pour toute personne qui lit le code. Haute.
- **Correction proposée :** comptes de démonstration dans un profil dédié, désactivé par défaut.
- **Résultat après correction :** à remplir.

## Captures

![V-08-connexion-admin.png](V-08-connexion-admin.png)

![V-08-liste-utilisateurs.png](V-08-liste-utilisateurs.png)

