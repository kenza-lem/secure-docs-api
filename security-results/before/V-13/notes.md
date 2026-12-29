# V-13 : les messages d'erreur révèlent des détails internes

- **Catégorie OWASP :** API8:2023 Security Misconfiguration (A02:2025 Security Misconfiguration) (fuite d'information par les erreurs)
- **Endpoint :** `GET /api/resources?q=...` (erreur 500 provoquée par V-04)
- **Compte utilisé :** Alice (`alice@example.test`)
- **Étapes :**
  1. Provoquer une erreur 500 (recherche `l'été`, cf. V-04).
  2. Lire le corps de la réponse d'erreur dans Burp (Response > Raw).
- **Résultat obtenu :** **HTTP 500** avec un corps JSON très détaillé :
  - `"exception":"org.hibernate.exception.SQLGrammarException"`
  - la **requête SQL complète** : `SELECT id, title, content, owner_id, ... FROM resources WHERE owner_id = 1 AND (title ILIKE '%l'été%' ...)`
  - une **pile d'appels** complète avec fichiers et numéros de ligne, dont `ma.enset.securedocs.resource.ResourceService.search(ResourceService.java:42)`
  - les couches internes Spring / Hibernate.
- **Conclusion : confirmée.** L'API renvoie la trace technique, le nom des classes et la requête
  SQL au client.
- **Impact et gravité :** **Moyenne à élevée.** Donne à un attaquant la structure de la base, la
  pile technique et confirme l'injection SQL (facilite son exploitation).
- **Correction proposée :** désactiver l'exposition des traces et messages détaillés
  (`server.error.include-stacktrace=never`, `include-message=never`) et renvoyer un corps d'erreur
  générique. (Phase « après ».)
- **Résultat après correction :** _à remplir plus tard._

## Preuves
- `01-reponse-500-stacktrace.png` — corps de la réponse 500 : exception, SQL et pile d'appels.

## Lien avec V-23
Les réponses 400 de V-23 affichent aussi le nom de l'exception et la pile d'appels Java :
la fuite ne concerne pas seulement les erreurs 500.
