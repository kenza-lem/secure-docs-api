# V-06 : expiration du jeton et déconnexion

- **Catégorie OWASP :** API2:2023 Broken Authentication (A07:2025 Authentication Failures)
- **Endpoint :** `GET /api/resources`
- **Compte utilisé :** Alice (`alice@example.test`, USER)
- **Étapes :**
  1. Envoi de `GET /api/resources` avec le jeton d'Alice dans le Repeater.
  2. Déconnexion dans le site, puis renvoi de la même requête, avec le même jeton.
- **Résultat obtenu :** **HTTP 200** après la déconnexion (19:59:40 GMT), avec les documents d'Alice.
- **Expiration :** `TokenService.createToken()` ne définit pas de champ `exp` : le jeton n'expire pas.
- **Conclusion : confirmée.** Le jeton marche encore après la déconnexion (test Burp) et n'expire pas
  (lecture du code). La déconnexion efface seulement la session dans le navigateur.
- **Impact et gravité :** **Élevée.** Un jeton volé reste utilisable sans limite de durée.
- **Correction proposée :** expiration courte (`exp`) et révocation du jeton à la déconnexion.
- **Résultat après correction :** _à remplir plus tard._

## Preuves
- `01-requete-jeton-200.png` : requête envoyée après la déconnexion et réponse 200, jeton masqué.
