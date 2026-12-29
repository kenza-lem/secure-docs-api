# Matrice ASVS 5.0 - SecureDocs

Je reprends des exigences ASVS 5.0 citées dans `docs/stride.md` (partie 6) et je les
relie à mes tests. Je ne remplis un résultat que si une preuve existe dans
`security-results/`. La colonne « Résultat v2 » reste vide : elle sera remplie après
les corrections.

Les résumés des exigences viennent de `docs/stride.md` (version 1.1), y compris
`V6.2.4`, qui y a été ajoutée avec le test V-24.

Niveau = niveau ASVS. Catégories couvertes : authentification, contrôle d'accès,
validation des entrées, jetons, configuration.

Attention : les tests V-01 à V-06 sont ceux de Kenza (membre 1). Je m'en sers ici
comme preuve pour certaines exigences, mais je ne les ai pas réalisés. Mes tests à
moi sont V-07 à V-12, V-15 et V-24.

| Exigence | Niveau | Protection prévue | Test | Résultat v1 | Preuve | Résultat v2 |
|---|---|---|---|---|---|---|
| V8.2.2 | 1 | Réserver chaque donnée aux personnes autorisées (IDOR/BOLA) | V-01, V-02 | Non respecté : Bob lit, modifie et supprime les documents d'Alice (200 / 200 / 204) | `security-results/before/V-01/notes.md`, `security-results/before/V-02/notes.md` | |
| V1.2.4 | 1 | Requêtes de base paramétrées contre l'injection | V-04 | Non respecté : `q` concaténé dans le SQL, apostrophe -> 500 | `security-results/before/V-04/notes.md` | |
| V3.2.2 | 1 | Afficher le texte sans l'interpréter comme du HTML | V-10 | Respecté à l'affichage (React échappe) ; l'API stocke quand même le HTML | `security-results/before/V-10/notes.md` | |
| V3.4.2 | 1 | Origine CORS fixe ou vérifiée dans une liste de confiance | V-11 | Non respecté : origine inconnue renvoyée, avec `Allow-Credentials: true` | `security-results/before/V-11/notes.md` | |
| V3.4.4 | 2 | Envoyer `X-Content-Type-Options: nosniff` | V-15 | Non respecté : en-tête absent | `security-results/before/V-15/notes.md`, `security-results/before/zap/` | |
| V3.4.6 | 2 | Interdire l'inclusion en cadre (`frame-ancestors`) | V-15 | Non respecté : ni `X-Frame-Options` ni CSP | `security-results/before/V-15/notes.md`, `security-results/before/zap/medium-03-clickjacking.png` | |
| V6.2.4 | 1 | Refuser les mots de passe les plus courants | V-24 | Partiellement respecté : min 8 et hachage BCrypt OK, mais un mot de passe très courant est accepté (valeur masquée) | `security-results/before/V-24/notes.md` | |
| V6.3.1 | 1 | Empêcher la force brute et le bourrage d'identifiants | V-07 | Non respecté : 12 échecs sans blocage, aucun 429 | `security-results/before/V-07/notes.md`, `security-results/before/V-07/requete.txt` | |
| V6.3.2 | 1 | Aucun compte par défaut actif | V-08 | Non respecté : compte admin de démo actif, mot de passe dans le code | `security-results/before/V-08/notes.md` | |
| V6.3.8 | 3 | Ne pas laisser deviner quels comptes existent | V-09 | Non respecté : l'inscription renvoie 409 si l'e-mail existe | `security-results/before/V-09/notes.md` | |
| V7.4.1 | 1 | Rendre la session inutilisable après la déconnexion ou l'expiration | V-06 | Non respecté : le jeton reste valable après la déconnexion | `security-results/before/V-06/notes.md` | |
| V9.2.1 | 1 | Refuser un jeton hors de sa période de validité | V-06 | Non respecté : jeton sans expiration (aucun `exp`) | `security-results/before/V-06/notes.md` | |
| V13.3.1 | 2 | Gérer les secrets hors du code source | V-05 | Non respecté : clé JWT d'exemple écrite dans le code | `security-results/before/V-05/notes.md` | |
| V13.4.5 | 2 | Ne pas exposer la supervision et la documentation | V-12 | Non respecté : `/actuator/env` public (noms visibles), Swagger public | `security-results/before/V-12/notes.md` | |

## Lecture rapide

- 14 exigences, 5 catégories.
- 12 non respectées, 1 partielle (V6.2.4), 1 respectée à l'affichage (V3.2.2).
- Chaque ligne renvoie à une preuve dans `security-results/before/`.
