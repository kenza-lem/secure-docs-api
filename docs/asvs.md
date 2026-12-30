# Matrice ASVS 5.0 - SecureDocs

Je reprends des exigences ASVS 5.0 citées dans `docs/stride.md` (partie 6) et je les
relie à mes tests. Je ne remplis un résultat que si une preuve existe dans
`security-results/`. La colonne « Résultat v2 » est remplie après les corrections,
avec un renvoi vers la preuve correspondante dans `security-results/after/`.

Les résumés des exigences viennent de `docs/stride.md` (version 1.1), y compris
`V6.2.4`, qui y a été ajoutée avec le test V-24.

Niveau = niveau ASVS. Catégories couvertes : authentification, contrôle d'accès,
validation des entrées, jetons, configuration.

Attention : les tests V-01 à V-06 sont ceux de Kenza (membre 1). Je m'en sers ici
comme preuve pour certaines exigences, mais je ne les ai pas réalisés. Mes tests à
moi sont V-07 à V-12, V-15 et V-24.

| Exigence | Niveau | Protection prévue | Test | Résultat v1 | Preuve | Résultat v2 |
|---|---|---|---|---|---|---|
| V8.2.2 | 1 | Réserver chaque donnée aux personnes autorisées (IDOR/BOLA) | V-01, V-02 | Non respecté : Bob lit, modifie et supprime les documents d'Alice (200 / 200 / 204) | `security-results/before/V-01/notes.md`, `security-results/before/V-02/notes.md` | **Respecté** : lecture/modification/suppression d'un document d'autrui refusées (404). `security-results/after/V-01/`, `after/V-02/` |
| V1.2.4 | 1 | Requêtes de base paramétrées contre l'injection | V-04 | Non respecté : `q` concaténé dans le SQL, apostrophe -> 500 | `security-results/before/V-04/notes.md` | **Respecté** : recherche paramétrée, `' OR '1'='1` → 200 sans injection ni 500 ; Semgrep 0 alerte. `security-results/after/V-04/`, `after/semgrep/` |
| V3.2.2 | 1 | Afficher le texte sans l'interpréter comme du HTML | V-10 | Respecté à l'affichage (React échappe) ; l'API stocke quand même le HTML | `security-results/before/V-10/notes.md` | **Respecté** : React échappe toujours + CSP stricte ajoutée côté API et frontend. `security-results/after/V-10/` |
| V3.4.2 | 1 | Origine CORS fixe ou vérifiée dans une liste de confiance | V-11 | Non respecté : origine inconnue renvoyée, avec `Allow-Credentials: true` | `security-results/before/V-11/notes.md` | **Respecté** : origine limitée à `http://localhost:5173` ; origine inconnue → aucune en-tête `Allow-Origin`. `security-results/after/V-11/` |
| V3.4.4 | 2 | Envoyer `X-Content-Type-Options: nosniff` | V-15 | Non respecté : en-tête absent | `security-results/before/V-15/notes.md`, `security-results/before/zap/` | **Respecté** : `X-Content-Type-Options: nosniff` présent ; ZAP ne signale plus l'absence. `security-results/after/V-10/`, `after/zap/` |
| V3.4.6 | 2 | Interdire l'inclusion en cadre (`frame-ancestors`) | V-15 | Non respecté : ni `X-Frame-Options` ni CSP | `security-results/before/V-15/notes.md`, `security-results/before/zap/medium-03-clickjacking.png` | **Respecté** : `X-Frame-Options: DENY` + CSP `frame-ancestors 'none'` (API et frontend) ; ZAP ne signale plus le clickjacking. `security-results/after/V-15/`, `after/zap/` |
| V6.2.4 | 1 | Refuser les mots de passe les plus courants | V-24 | Non respecté : aucune liste de blocage (min 8 et hachage BCrypt OK), un mot de passe très courant est accepté (valeur masquée) | `security-results/before/V-24/notes.md` | **Partiel** : mot de passe de la liste de blocage refusé (400). `security-results/after/V-24/` Limite : la liste contient 39 mots de passe, l'exigence en demande au moins 3 000. |
| V6.3.1 | 1 | Empêcher la force brute et le bourrage d'identifiants | V-07 | Non respecté : 12 échecs sans blocage, aucun 429 | `security-results/before/V-07/notes.md`, `security-results/before/V-07/requete.txt` | **Respecté** : 5 échecs → 401 puis **429** au 6e. `security-results/after/V-07/` |
| V6.3.2 | 1 | Aucun compte par défaut actif | V-08 | Non respecté : compte admin de démo actif, mot de passe dans le code | `security-results/before/V-08/notes.md` | **Respecté** : hors profil `demo`, aucun compte de démo créé (base neuve → 401) ; les comptes de démo déjà présents voient leur mot de passe remplacé au démarrage par une valeur aléatoire, sans suppression (ancien mdp → 401). `security-results/after/V-08/` (tests `V08DemoProfileTest`, `DemoAccountNeutralizerTest`) |
| V6.3.8 | 3 | Ne pas laisser deviner quels comptes existent | V-09 | Non respecté : l'inscription renvoie 409 si l'e-mail existe | `security-results/before/V-09/notes.md` | **Partiel** : même réponse (201, même corps) pour un e-mail nouveau, répété ou existant. `security-results/after/V-09/` Limite : à la connexion, l'empreinte BCrypt n'est pas calculée si l'e-mail est inconnu ; l'écart de temps possible n'a pas été mesuré. |
| V7.4.1 | 1 | Rendre la session inutilisable après la déconnexion ou l'expiration | V-06 | Non respecté : le jeton reste valable après la déconnexion | `security-results/before/V-06/notes.md` | **Respecté** : jeton révoqué à la déconnexion (`jti` en liste de refus), réutilisation → 401. `security-results/after/V-06/` |
| V9.2.1 | 1 | Refuser un jeton hors de sa période de validité | V-06 | Non respecté : jeton sans expiration (aucun `exp`) | `security-results/before/V-06/notes.md` | **Respecté** : jeton avec `exp` (TTL 30 min) ; jeton forgé avec l'ancienne clé → 401. `security-results/after/V-06/`, `after/V-05/` |
| V13.3.1 | 2 | Gérer les secrets hors du code source | V-05 | Non respecté : clé JWT d'exemple écrite dans le code | `security-results/before/V-05/notes.md` | **Partiel** : clé lue depuis `JWT_SECRET` (hors code), démarrage refusé si absente/<32 o ; ancienne clé rejetée. `security-results/after/V-05/` Limite : la clé reste dans un fichier `.env` local, sans gestionnaire de secrets. |
| V13.4.5 | 2 | Ne pas exposer la supervision et la documentation | V-12 | Non respecté : `/actuator/env` public (noms visibles), Swagger public | `security-results/before/V-12/notes.md` | **Respecté** : seul `/actuator/health` public (statut seul) ; `env`/`beans`/… → 401/404 ; Swagger seulement sous profil `demo`. ZAP (scan basé sur OpenAPI) ne signale aucune fuite Actuator. `security-results/after/V-12/`, `after/zap/` |

## Lecture rapide

- 14 exigences, 5 catégories.
- **v1** : 13 non respectées, 1 respectée à l'affichage (V3.2.2).
- **v2** : 11 respectées et 3 partielles (V6.2.4, V6.3.8, V13.3.1).
- Chaque ligne renvoie à une preuve dans `security-results/before/` (v1) et
  `security-results/after/` (v2).

> Les tests V-13 et V-23 (robustesse/validation, membre 1) ne figurent pas comme exigences
> ASVS distinctes ci-dessus mais sont corrigés et vérifiés en v2 : erreurs génériques sans
> pile Java (`after/V-13/`) et validation des entrées toujours active (`after/V-23/`).
