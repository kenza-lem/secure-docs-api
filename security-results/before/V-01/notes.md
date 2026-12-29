# V-01 : Bob peut lire un document d'Alice (BOLA / IDOR)

- **Catégorie OWASP :** API1:2023 Broken Object Level Authorization (A01:2025 Broken Access Control)
- **Endpoint :** `GET /api/resources/{id}`
- **Compte utilisé :** Bob (`bob@example.test`), avec son propre jeton
- **Étapes :**
  1. Connexion en tant que Bob, ouverture d'un de ses documents (requête de lecture légitime).
  2. Requête envoyée au Repeater de Burp.
  3. Dans la requête, le numéro du document est remplacé par `1` (« Contrat de stage », appartenant à Alice).
  4. Envoi de la requête avec le jeton de Bob.
- **Résultat obtenu :** **HTTP 200**. Le corps renvoie le document d'Alice :
  `"id":1, "title":"Contrat de stage", "owner":"alice@example.test"`.
- **Conclusion : confirmée.** Bob lit un document dont il n'est pas propriétaire. L'API ne vérifie pas que l'appelant possède la ressource demandée.
- **Impact et gravité :** **Élevée.** Tout utilisateur authentifié peut lire les documents de n'importe qui en devinant les `id` (séquentiels). Fuite de données confidentielles.
- **Correction proposée :** vérifier côté service que `resource.owner == utilisateur courant` avant de renvoyer la ressource ; sinon répondre 404. (À implémenter en phase « après ».)
- **Résultat après correction :** _à remplir plus tard._

## Preuves
- `01-requete-repeater.png` — requête `GET /api/resources/1` avec le jeton de Bob (masqué).
- `02-reponse-200.png` — réponse 200 avec le contenu d'Alice.
