# V-15 : en-têtes de sécurité

- **Catégorie OWASP :** A05:2021 Security Misconfiguration (ASVS V3.4.4, V3.4.6, V14.3.2)
- **Endpoint :** `GET /api/resources`
- **Compte utilisé :** compte USER personnel
- **Étapes :** lecture des en-têtes de la réponse.
- **Résultat obtenu :** `200` sans `X-Content-Type-Options`, `X-Frame-Options`, `Content-Security-Policy`, `Cache-Control`.
- **Conclusion :** confirmée.
- **Impact et gravité :** cache ou mauvaise interprétation des réponses. Basse.
- **Correction proposée :** retirer `headers.disable()` et ajouter la CSP.
- **Résultat après correction :** à remplir.

## Captures

![V-15-entetes.png](V-15-entetes.png)

