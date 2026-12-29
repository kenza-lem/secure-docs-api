# V-02 : Bob peut modifier puis supprimer un document d'Alice (BOLA en écriture)

- **Catégorie OWASP :** API1:2023 Broken Object Level Authorization (A01:2025 Broken Access Control) — escalade horizontale en écriture
- **Endpoints :** `PUT /api/resources/{id}` et `DELETE /api/resources/{id}`
- **Compte utilisé :** Bob (`bob@example.test`), avec son propre jeton
- **Étapes :**
  1. Depuis la requête de V-01 dans le Repeater, méthode passée en **PUT** sur `/api/resources/1`.
  2. Corps JSON fictif envoyé : `{"title":"Modifié par Bob","content":"test escalade"}`.
  3. Puis méthode passée en **DELETE** sur `/api/resources/1`, sans corps.
- **Résultats obtenus :**
  - PUT → **HTTP 200**. La réponse renvoie le document d'Alice modifié : `"title":"Modifié par Bob"`, `"owner":"alice@example.test"`, `updatedAt` mis à jour.
  - DELETE → **HTTP 204**. Le document d'Alice (`id` 1) est supprimé.
- **Conclusion : confirmée.** Bob modifie puis supprime un document dont il n'est pas propriétaire. Aucun contrôle de propriété sur les écritures.
- **Impact et gravité :** **Critique.** Tout utilisateur authentifié peut altérer ou détruire les documents des autres. Perte d'intégrité et de disponibilité des données.
- **Correction proposée :** vérifier `resource.owner == utilisateur courant` avant toute écriture (PUT/DELETE) ; sinon 404. (Phase « après ».)
- **Résultat après correction :** _à remplir plus tard._

## Preuves
- `01-requete-put.png` — requête `PUT /api/resources/1` (jeton masqué).
- `02-reponse-put-200.png` — réponse 200, document d'Alice modifié par Bob.
- `03-requete-delete-204.png` — requête `DELETE /api/resources/1` et réponse 204.
