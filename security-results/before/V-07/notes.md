# V-07 : force brute sur la connexion

- **Catégorie OWASP :** A07:2021 Identification and Authentication Failures (ASVS V6.3.1)
- **Endpoint :** `POST /api/auth/login`
- **Compte utilisé :** mon compte de test (Burp), `alice@example.test` (curl)
- **Étapes :** série de mauvais mots de passe avec Burp Intruder, puis 12 essais avec curl et une connexion avec le bon mot de passe.
- **Résultat obtenu :** Intruder : 10 réponses `401`, aucune `429` (la ligne en `400` vient d'une faute dans la valeur). curl : 12 `401` puis `200`.
- **Conclusion :** confirmée.
- **Impact et gravité :** prise de compte possible. Haute.
- **Correction proposée :** limiter les essais, répondre `429`.
- **Résultat après correction :** à remplir.

## Captures

![V-07-burp-401.png](V-07-burp-401.png)

![V-07-burp-intruder.png](V-07-burp-intruder.png)

