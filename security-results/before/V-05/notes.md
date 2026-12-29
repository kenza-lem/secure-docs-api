# V-05 : la clé de signature des jetons est écrite dans le code

- **Catégorie OWASP :** API2:2023 Broken Authentication (A04:2025 Cryptographic Failures, clé en dur)
- **Composant :** `backend/src/main/java/ma/enset/securedocs/config/JwtConfig.java`, constante `SECRET`
- **Compte utilisé :** aucun (lecture du code)
- **Étapes :**
  1. Ouverture de `JwtConfig.java`.
  2. Lecture de la constante `SECRET`, utilisée par `key()` pour signer et vérifier les jetons (HS256).
- **Résultat obtenu :** la clé est en clair dans le code source, et c'est une valeur d'exemple connue.
  Pas de code HTTP : ce test est une revue de code.
- **Conclusion : confirmée** pour la présence de la clé dans le code.
  La fabrication d'un faux jeton ADMIN n'a pas été testée.
- **Impact et gravité :** **Critique.** Avec cette clé, une personne pourrait signer un jeton pour
  n'importe quel compte ou rôle, sans mot de passe.
- **Correction proposée :** clé aléatoire d'au moins 256 bits, lue dans une variable d'environnement,
  hors de Git ; remplacer la clé actuelle.
- **Résultat après correction :** _à remplir plus tard._

## Preuves
- `01-code-cle-en-dur.png` : constante `SECRET`, valeur masquée. Les numéros de ligne de la capture
  sont décalés d'une ligne par rapport au tag `v1` (`SECRET` y est à la ligne 19).
