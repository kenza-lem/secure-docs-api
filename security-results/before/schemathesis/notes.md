# Schemathesis : tests automatiques de l'API

- **Version :** Schemathesis 4.36.5 (image Docker officielle)
- **Contrat :** `docs/openapi.json`, 8 endpoints sur 8 testés
- **Compte utilisé :** Alice (`alice@example.test`, USER)
- **Options :** `--max-examples 30 --seed 42`
- **Résultat :** 717 essais, 39 échecs uniques
- **Précaution :** base locale sauvegardée avant, puis restaurée et vérifiée identique après.

| Code | Nombre | Signification | Classement |
|---|---|---|---|
| ST101 | 2 | Erreur 500 | **Vrais problèmes** (détail ci-dessous) |
| ST102 | 8 | Erreur 500 avec `multipart/form-data` incomplet | **Vrai problème, gravité faible** : une seule cause, commune aux 8 endpoints |
| ST201 | 2 | Nombre ou booléen accepté à la place d'un texte | Écart mineur : la valeur est convertie en texte |
| ST202 | 2 | Titre ou contenu vide refusé (400) | **Faux positif de sécurité** : l'API a raison, le contrat ne décrit pas `@NotBlank` |
| ST103 | 20 | Code de réponse absent du contrat (surtout 400, 401, 404, 409) | Documentation incomplète, pas une faille ; les 500 sont traités plus haut |
| ST204 | 5 | 400 au lieu de 405 pour la méthode `QUERY` | Écart de conformité, pas une faille |

## Les erreurs 500, vérifiées à la main
1. **`GET /api/resources?q=...`** : une apostrophe donne `SQLGrammarException`. C'est la faille V-04.
2. **`POST /api/auth/login`** : un caractère nul (`\u0000`) dans `email` donne
   `DataIntegrityViolationException` au lieu d'un refus 400 ou 401. Problème nouveau : entrée mal validée.
3. **`Content-Type: multipart/form-data` sans délimiteur** : `MultipartException`, 500 au lieu de 400 ou 415.

Les réponses affichent aussi le nom des exceptions et la pile Java : voir V-13.

## Ce que cette analyse n'a pas signalé
Les failles V-01 à V-03 : avec un seul compte, l'outil ne sait pas à qui appartient un document
ni quel rôle est attendu.

## Corrections proposées
- Requête paramétrée pour la recherche.
- Valider `email` à la connexion (`@Email`, `@Size`) et refuser le caractère nul.
- Gestionnaire d'erreurs global : réponse 4xx courte pour les entrées invalides, sans détail interne.
- Compléter le contrat OpenAPI (codes d'erreur, champs non vides).

## Résultat après correction
_À remplir plus tard : relancer avec les mêmes options._

## Preuves
- `rapport.txt`, `rapport-junit.xml`, `rapport.json` : jetons filtrés.
