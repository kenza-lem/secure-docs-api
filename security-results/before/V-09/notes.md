# V-09 : énumération des comptes

- **Catégorie OWASP :** A07:2021 Identification and Authentication Failures (ASVS V6.3.8)
- **Endpoint :** `POST /api/auth/register`
- **Compte utilisé :** aucun
- **Étapes :** inscription avec un e-mail déjà enregistré.
- **Résultat obtenu :** `409` `Email already registered`.
- **Conclusion :** confirmée à l'inscription. Les durées de connexion n'ont pas été comparées.
- **Impact et gravité :** on sait qui a un compte. Moyenne.
- **Correction proposée :** même réponse que l'e-mail existe ou non.
- **Résultat après correction :** à remplir.

## Captures

![V-09-inscription-409.png](V-09-inscription-409.png)

