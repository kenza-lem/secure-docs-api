# V-04 — Injection SQL dans la recherche

- **Avant (v1)** : la recherche concaténait le paramètre `q` dans une requête SQL
  (injection possible, fuite inter-utilisateur).
- **Correction** : requête **paramétrée** JPQL `@Query` filtrée par `:userId` et `:text`.
  Fichiers : `resource/ResourceRepository.java`, `resource/ResourceService.java`.
- **Après (v2)** : `GET /api/resources?q=' OR '1'='1` → **200**, **0 résultat**
  (la chaîne est traitée comme une donnée, périmètre limité au propriétaire).
  Test automatique : `SecurityFixTests.searchIsNotSqlInjectable`.
