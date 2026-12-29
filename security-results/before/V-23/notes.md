# V-23 : validation des entrées

- **Catégorie OWASP :** A05:2025 Injection (validation des entrées, partie 5.3 de l'énoncé)
- **Endpoints :** `POST /api/resources` et `GET /api/resources/{id}`
- **Compte utilisé :** Alice (`alice@example.test`, USER)
- **Étapes et résultats :**

| Essai | Entrée | Code | Exception |
|---|---|---|---|
| 1 | `title` vide | **400** | `MethodArgumentNotValidException` |
| 2 | `title` de 201 caractères (limite : 200) | **400** | `MethodArgumentNotValidException` |
| 3 | `id` = `abc` | **400** | `MethodArgumentTypeMismatchException` |

- **Conclusion : non confirmée.** L'API refuse les trois entrées invalides.
- **Protection en place :** `@NotBlank` et `@Size(max = 200)` sur `ResourceRequest.title` ;
  `id` converti en `Long` par Spring.
- **Limite du test :** seuls ces trois cas ont été essayés. La recherche (`q`) est traitée dans V-04.
- **Impact et gravité :** sans objet pour la validation.
- **Correction proposée :** aucune pour la validation. Les réponses 400 affichent la pile d'erreurs
  Java : ce problème est traité dans V-13.
- **Résultat après correction :** _à remplir plus tard (vérifier que les trois essais donnent encore 400)._

## Preuves
- `01-titre-vide-400.png`
- `02-titre-trop-long-400.png` : jeton masqué.
- `03-id-non-numerique-400.png` : jeton masqué. Le corps visible dans cette requête GET est un reste
  de l'essai précédent ; l'erreur porte bien sur le paramètre `id`.
