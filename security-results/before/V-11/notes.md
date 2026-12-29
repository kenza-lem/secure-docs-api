# V-11 : CORS ouvert

- **Catégorie OWASP :** A05:2021 Security Misconfiguration (ASVS V3.4.2)
- **Endpoint :** `OPTIONS /api/resources`
- **Compte utilisé :** aucun
- **Étapes :** requête avec `Origin: http://evil.example`.
- **Résultat obtenu :** `200`, origine renvoyée avec `Access-Control-Allow-Credentials: true`.
- **Conclusion :** confirmée.
- **Impact et gravité :** un site inconnu peut lire les réponses ; le jeton n'est pas envoyé automatiquement. Moyenne.
- **Correction proposée :** autoriser seulement `http://localhost:5173`.
- **Résultat après correction :** à remplir.

## Captures

![V-11-cors.png](V-11-cors.png)

