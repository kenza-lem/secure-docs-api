# V-24 : politique de mot de passe

- **Catégorie OWASP :** A07:2021 Identification and Authentication Failures
- **Endpoint :** `POST /api/auth/register`, table `app_users`
- **Compte utilisé :** `court@test.local`, `commun@test.local`
- **Étapes :** mot de passe de 3 caractères, puis `password123`, puis lecture des hashs.
- **Résultat obtenu :** court refusé (`400`, 8 à 72). `password123` accepté (`201`). Hachage BCrypt.
- **Conclusion :** partiellement confirmée.
- **Impact et gravité :** mot de passe courant facile à deviner. Moyenne (proposée).
- **Correction proposée :** refuser les mots de passe courants.
- **Résultat après correction :** à remplir.

## Captures

![V-24-commun.png](V-24-commun.png)

![V-24-court.png](V-24-court.png)

![V-24-hash.png](V-24-hash.png)

