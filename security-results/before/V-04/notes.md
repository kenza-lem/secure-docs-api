# V-04 : injection SQL dans la recherche

- **Catégorie OWASP :** A05:2025 Injection (SQL)
- **Endpoint :** `GET /api/resources?q=...`
- **Compte utilisé :** Alice (`alice@example.test`)
- **Cause (code) :** `ResourceService.search()`, lignes 37-42. Le texte de recherche est
  concaténé directement dans une requête SQL native :
  `... title ILIKE '%" + text + "%' ...` (ligne 40). Aucune requête paramétrée.
- **Étapes :**
  1. Dans la barre de recherche, saisie d'un terme contenant une apostrophe : `l'été`.
  2. Observation de la requête `GET /api/resources?q=l%27%C3%A9t...` dans Burp.
- **Résultat obtenu :** **HTTP 500**. L'apostrophe ferme la chaîne SQL et casse la requête.
  Le site affiche « Le serveur a rencontré une erreur. »
- **Conclusion : confirmée.** L'entrée utilisateur modifie la structure de la requête SQL :
  le champ de recherche est injectable.
- **Impact et gravité :** **Critique.** Une injection SQL peut permettre de lire ou modifier
  des données au-delà de ses propres documents.
- **Correction proposée :** utiliser une requête paramétrée (paramètre lié `:text`) ou l'API
  de persistance (JPA) au lieu de concaténer. (Phase « après ».)
- **Résultat après correction :** _à remplir plus tard._

## Preuves
- `01-code-search-concatenation.png` — code vulnérable (concaténation de `text`).
- `02-recherche-500-burp.png` — requête `?q=l'été` → 500, et message d'erreur côté site.
- `03-reponse-500-detail-sql.png` — corps de la réponse 500 montrant la requête SQL avec le texte injecté.

## Lien avec V-13
La réponse d'erreur 500 sert aussi à V-13 (vérifier si des détails Java/SQL fuitent dans le corps).
