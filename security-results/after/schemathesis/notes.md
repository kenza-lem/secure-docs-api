# Schemathesis — tests automatiques de l'API (après correction)

- **Version :** Schemathesis 4.36.5 (image Docker officielle) — identique au passage « avant ».
- **Contrat :** `docs/openapi.json`, 8 endpoints sur 8 testés.
- **Compte utilisé :** Alice (`alice@example.test`, USER), jeton injecté via `-H Authorization`
  (filtré par Schemathesis dans les rapports : `[Filtered]`).
- **Options :** `--max-examples 30 --seed 42` — identiques.
- **Résultat :** **445 essais, 20 échecs uniques** (avant : 717 essais, 39 échecs uniques).
- **Précaution :** base locale sauvegardée avant (`securedocs-pre-schemathesis.sql`), puis
  restaurée et vérifiée identique après (6 comptes, 5 documents).

## Avant vs après

| Code | Avant | Après | Lecture |
|---|---|---|---|
| ST101 Server error (500) | 2 | **2** | Voir ci-dessous. L'ancien 500 d'injection SQL (V-04) a disparu ; les 2 restants sont une autre cause (octet nul). |
| ST102 multipart incomplet → 500 | 8 | **0** | Non reproduit à ce passage, mais présent au passage de contrôle ci-dessous. |
| ST202 requête valide refusée (400) | 2 | 2 | **Faux positif de sécurité** : l'API refuse à juste titre un titre/contenu vide (`@NotBlank`, V-23) ; le contrat ne le décrit pas. |
| ST201 valeur hors type acceptée | 2 | 1 | Écart mineur : nombre/booléen converti en texte. |
| ST103 code non documenté | 20 | 15 | Documentation incomplète (400, 401, 404 et désormais **429** du nouveau quota V-07), pas une faille. |

## Les 2 erreurs 500 restantes, vérifiées
Les deux proviennent d'un **octet nul (`\u0000`) dans `title`/`content`**, que PostgreSQL
refuse (`DataIntegrityViolationException`) :

- `POST /api/resources` avec `"title": "\u00e3\u0000\u00aa"` → 500.
- `PUT /api/resources/{id}` avec un `\u0000` dans le contenu → 500.

- **Important (lié à V-13)** : la réponse est désormais **générique** —
  `{"timestamp","status":500,"error":"Internal Server Error","path":...}`, **sans pile Java,
  nom de classe ni SQL** (contrairement à la v1). L'injection SQL de la v1 (apostrophe → 500
  avec `SQLGrammarException`) ne se reproduit plus (V-04).
- **Limite (hors périmètre des corrections demandées)** : transformer ces 500 d'entrée
  malformée en **400** demanderait un gestionnaire d'exceptions global
  (`DataIntegrityViolationException` → 400) ; ce n'était pas dans la liste de corrections de
  cette v2. À proposer en suivi.

## Avertissements « Authentication failed » (attendus)
- `GET /api/admin/users` → seulement **403** avec un jeton USER : c'est le **comportement
  correct** (V-03), pas un défaut d'authentification.
- `POST /api/auth/login` → **401** : Schemathesis envoie des identifiants aléatoires, donc le
  refus est normal.

## Preuves
- `rapport.txt` (console), `junit-*.xml` (JUnit), `schema-coverage.html` (si généré).
  Jetons filtrés (`[Filtered]`).

## Passage de contrôle sur la v2 (30/12/2026)
Le passage ci-dessus a généré moins d'essais que celui de la v1 (445 contre 717). Il a donc été
relancé avec les mêmes options (`--max-examples 30 --seed 42`), sur une base neuve et jetable :
**709 essais, 37 écarts uniques**. C'est ce passage qui se compare à la v1.

| Code | v1 | v2, passage 1 | v2, contrôle |
|---|---|---|---|
| ST101 | 2 | 2 | 1 |
| ST102 | 8 | 0 | 7 |
| ST103 | 20 | 15 | 20 |
| ST201 | 2 | 1 | 2 |
| ST202 | 2 | 2 | 2 |
| ST204 | 5 | 0 | 5 |
| **Total** | **39** | **20** | **37** |

- **Confirmé :** l'erreur 500 due à l'injection SQL (V-04) a disparu.
- **Encore ouverts en v2 :** `multipart/form-data` incomplet → 500 (ST102), méthode `QUERY` → 400 au
  lieu de 405 (ST204), caractère nul dans l'e-mail de connexion → 500 (ST101). Les réponses sont
  génériques, sans pile Java ni SQL.
- **Preuve :** `rapport-controle.txt` (jetons et mots de passe filtrés).
