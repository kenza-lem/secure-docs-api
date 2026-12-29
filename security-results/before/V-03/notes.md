# V-03 : une simple utilisatrice accède à l'endpoint d'administration (BFLA)

- **Catégorie OWASP :** API5:2023 Broken Function Level Authorization (A01:2025 Broken Access Control)
- **Endpoint :** `GET /api/admin/users`
- **Compte utilisé :** Alice (`alice@example.test`), rôle **USER**
- **Étapes :**
  1. Connexion en tant qu'Alice (USER).
  2. Requête authentifiée d'Alice envoyée au Repeater.
  3. Chemin modifié en `GET /api/admin/users`.
- **Résultat obtenu :** **HTTP 200**. La réponse renvoie la liste complète des comptes
  (`id`, `email`, `role`), par ex. `alice@example.test` (USER), `bob@example.test` (USER), etc.
- **Conclusion : confirmée.** Un compte USER accède à une fonction réservée aux ADMIN.
  Aucune règle n'exige le rôle ADMIN sur `/api/admin/**`.
- **Impact et gravité :** **Élevée.** Fuite de la liste des utilisateurs (adresses e-mail, rôles).
  Reconnaissance facilitée pour d'autres attaques.
- **Correction proposée :** exiger le rôle ADMIN sur `/api/admin/**` dans la configuration de
  sécurité (ex. `requestMatchers("/api/admin/**").hasRole("ADMIN")`). (Phase « après ».)
- **Résultat après correction :** _à remplir plus tard._

## Preuves
- `01-requete-admin-users-200.png` — requête `GET /api/admin/users` (jeton masqué) et réponse 200 avec la liste des comptes.
