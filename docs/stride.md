# SecureDocs : modélisation des menaces (STRIDE)

| | |
|---|---|
| Version du document | 1.0 |
| Date | 29 décembre 2026 |
| Version analysée | v1, volontairement vulnérable (backend `0c0eab6`, frontend `ebf826d`) |
| Auteurs | *à compléter* |

> Projet pédagogique, exécuté uniquement en local avec des données fictives.

Chemins abrégés : `auth/`, `admin/`, `config/`, `resource/` et `user/` se trouvent dans
`backend/src/main/java/ma/enset/securedocs/`. `application.yml` se trouve dans
`backend/src/main/resources/`.

## 1. Synthèse et périmètre

SecureDocs gère des documents confidentiels. Un utilisateur gère les siens, un
administrateur voit tous les documents et la liste des comptes.

L'analyse retient **22 menaces : 12 hautes, 7 moyennes et 3 basses**. Les plus graves
(score 9) sont l'accès aux documents d'autrui, l'injection SQL, la fabrication de jetons,
la force brute et le compte administrateur de démonstration.

Ce document a été rédigé après le développement de la v1. Il décrit des menaces déduites de
la lecture du code. Aucune n'est présentée comme prouvée : les tests restent à faire.

### Inclus

- L'API REST Spring Boot (`backend/`) et l'interface React (`frontend/`).
- La base PostgreSQL et sa configuration (`docker-compose.yml`, `.env.example`).
- Les endpoints techniques : Actuator, OpenAPI et Swagger UI.

### Exclu

- La sécurité du poste, de Windows et de Docker Desktop.
- La sécurité de GitHub et la chaîne d'approvisionnement (dépendances Maven et npm).
- L'hébergement en production, qui n'est pas prévu.

### Hypothèses

- **H1.** L'attaquant peut joindre l'API. En réalité, elle n'écoute que sur `127.0.0.1`
  (`application.yml`) : sans cette hypothèse, tous les scores seraient bas et sans intérêt.
- **H2.** L'impact est évalué comme si les documents étaient réels.
- **H3.** N'importe qui peut créer un compte USER (`auth/AuthController.java`, `register`).
  « Être connecté » n'est donc pas un obstacle pour un attaquant.
- **H4.** L'attaquant peut lire le code source.
- **H5.** Le jeton circule dans l'en-tête `Authorization`, jamais dans un cookie
  (`frontend/src/lib/api.ts`). Le navigateur ne l'envoie pas tout seul : le CSRF classique
  n'est donc pas retenu comme menace.

## 2. Architecture

### Diagramme de flux

```mermaid
flowchart LR
    E1([E1 Visiteur anonyme])
    E2([E2 Utilisateur USER])
    E3([E3 Administrateur ADMIN])

    subgraph NAV["Navigateur (zone non fiable)"]
        P1[P1 Interface React]
        D3[(D3 sessionStorage)]
    end

    subgraph API["API Spring Boot, port 8082"]
        P2[P2 Filtre de sécurité]
        P3[P3 Authentification]
        P4[P4 Gestion des documents]
        P5[P5 Administration]
        P6[P6 Actuator et OpenAPI]
        D4[(D4 Configuration et clé JWT)]
    end

    subgraph BDD["PostgreSQL, port 5433"]
        D1[(D1 app_users)]
        D2[(D2 resources)]
    end

    E1 -->|F1| P1
    E2 -->|F1| P1
    E3 -->|F1| P1
    P1 <-->|F2| D3
    P1 -->|"F3 (TB1)"| P2
    P1 -->|"F4 (TB1, TB3)"| P2
    P1 -->|"F5 (TB1, TB3, TB4)"| P2
    E1 -->|"F6 (TB1)"| P2
    P2 -->|F3| P3
    P2 -->|F4| P4
    P2 -->|F5| P5
    P2 -->|F6| P6
    P3 -->|"F7 (TB2)"| D1
    P4 -->|"F8 (TB2)"| D2
    P4 -->|"F9 (TB2)"| D1
    P5 -->|"F10 (TB2)"| D1
    D4 -->|F11| P2
    D4 -->|F11| P3
```

### Éléments

| Id | Élément | Fichiers |
|---|---|---|
| E1 | Visiteur anonyme, sans jeton | |
| E2 | Utilisateur connecté, rôle USER | `user/Role.java` |
| E3 | Administrateur connecté, rôle ADMIN | `user/Role.java` |
| P1 | Interface React exécutée dans le navigateur | `frontend/src/App.tsx` |
| P2 | Filtre de sécurité : JWT, CORS, règles d'accès | `config/SecurityConfig.java`, `config/JwtConfig.java` |
| P3 | Inscription, connexion, création du jeton | `auth/AuthController.java`, `auth/TokenService.java` |
| P4 | Lecture, recherche, création, modification, suppression | `resource/ResourceController.java`, `resource/ResourceService.java` |
| P5 | Liste des comptes | `admin/AdminController.java` |
| P6 | Supervision et documentation de l'API | `application.yml`, `config/OpenApiConfig.java` |
| D1 | Table `app_users` : e-mail, hash BCrypt, rôle | `user/User.java` |
| D2 | Table `resources` : titre, contenu, propriétaire, dates | `resource/Resource.java` |
| D3 | `sessionStorage` : jeton et utilisateur connecté | `frontend/src/lib/session.ts` |
| D4 | Fichier `.env`, `application.yml` et clé JWT écrite dans le code | `config/JwtConfig.java`, `.env.example` |

### Frontières de confiance

| Id | Frontière | Pourquoi |
|---|---|---|
| TB1 | Navigateur / API | Tout ce qui vient du client peut être falsifié |
| TB2 | API / base de données | Une requête mal construite donne accès à toutes les données |
| TB3 | Anonyme / connecté | Frontière logique, qui repose sur la validité du JWT |
| TB4 | USER / ADMIN | Frontière logique, qui repose sur le rôle. Non contrôlée en v1 pour P5 |

### Flux

| Id | De → vers | Données | Protocole | Frontières |
|---|---|---|---|---|
| F1 | E1, E2, E3 → P1 | Saisies et affichage | HTTP, port 5173 | |
| F2 | P1 ↔ D3 | Jeton, identifiant, e-mail, rôle | API du navigateur | |
| F3 | P1 → P2 → P3 | E-mail et mot de passe ; retour : jeton et compte | HTTP, JSON | TB1 |
| F4 | P1 → P2 → P4 | Jeton, `id`, `q`, titre, contenu ; retour : documents | HTTP, JSON | TB1, TB3 |
| F5 | P1 → P2 → P5 | Jeton ; retour : liste des comptes | HTTP, JSON | TB1, TB3, TB4 |
| F6 | E1 → P2 → P6 | Appels directs ; retour : informations techniques | HTTP, JSON | TB1 |
| F7 | P3 → D1 | E-mail, hash, rôle | JDBC | TB2 |
| F8 | P4 → D2 | Documents, texte de recherche | JDBC | TB2 |
| F9 | P4 → D1 | Propriétaire d'un document | JDBC | TB2 |
| F10 | P5 → D1 | Tous les comptes | JDBC | TB2 |
| F11 | D4 → P2, P3 | Clé de signature, paramètres | Mémoire, fichier | |

## 3. Actifs sensibles et surfaces d'attaque

### Actifs

Notes de 1 (faible) à 3 (fort) en confidentialité (C), intégrité (I) et disponibilité (D).

| Id | Actif | C | I | D | Raison |
|---|---|---|---|---|---|
| A1 | Documents (D2) | 3 | 3 | 2 | C'est la raison d'être de l'application |
| A2 | Comptes : e-mails et rôles (D1) | 2 | 3 | 2 | Données personnelles ; le rôle décide des droits |
| A3 | Hashs des mots de passe (D1) | 3 | 3 | 2 | Un hash volé peut être attaqué hors ligne |
| A4 | Jetons JWT (D3) | 3 | 3 | 1 | Qui a le jeton a le compte |
| A5 | Clé de signature JWT (D4) | 3 | 3 | 2 | Permet de fabriquer n'importe quel jeton |
| A6 | Identifiants de la base (D4) | 3 | 2 | 2 | Donnent accès à toutes les données |
| A7 | Service API | 1 | 2 | 2 | Sans l'API, plus aucun document n'est accessible |
| A8 | Traces des actions (prévu) | 2 | 3 | 2 | Preuves en cas d'incident ; aucune trace applicative en v1 |

### Surfaces d'attaque

| Id | Surface | Accès en v1 | Entrées contrôlées par le client |
|---|---|---|---|
| S1 | `POST /api/auth/register` | Public | E-mail, mot de passe |
| S2 | `POST /api/auth/login` | Public | E-mail, mot de passe |
| S3 | `GET /api/resources` | Connecté | `q` |
| S4 | `POST /api/resources` | Connecté | Titre, contenu |
| S5 | `GET /api/resources/{id}` | Connecté, propriétaire non vérifié | `id` |
| S6 | `PUT /api/resources/{id}` | Connecté, propriétaire non vérifié | `id`, titre, contenu |
| S7 | `DELETE /api/resources/{id}` | Connecté, propriétaire non vérifié | `id` |
| S8 | `GET /api/admin/users` | Connecté, rôle non vérifié | |
| S9 | `/actuator/**` | Public | Chemin, corps de la requête |
| S10 | `/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html` | Public | |
| S11 | En-tête `Authorization` | Toutes les routes protégées | Jeton JWT |
| S12 | En-tête `Origin` (CORS) | Toutes les routes | Origine |
| S13 | Affichage dans l'interface React | Navigateur | Titre et contenu stockés |
| S14 | Port PostgreSQL 5433 | Machine locale (`docker-compose.yml`) | Identifiants, requêtes |
| S15 | Code source | Membres du dépôt | |

## 4. Méthode

### Catégories STRIDE

| Lettre | Catégorie | Propriété menacée | Question posée |
|---|---|---|---|
| S | Usurpation d'identité (*Spoofing*) | Authentification | Peut-on se faire passer pour un autre ? |
| T | Falsification (*Tampering*) | Intégrité | Peut-on modifier ce qu'on ne devrait pas ? |
| R | Répudiation (*Repudiation*) | Traçabilité | Peut-on nier une action ? |
| I | Divulgation (*Information disclosure*) | Confidentialité | Peut-on lire ce qu'on ne devrait pas ? |
| D | Déni de service (*Denial of service*) | Disponibilité | Peut-on bloquer le service ? |
| E | Élévation de privilèges (*Elevation of privilege*) | Autorisation | Peut-on obtenir plus de droits ? |

### Échelle

**Score = probabilité × impact.**

| Note | Probabilité | Impact |
|---|---|---|
| 1 | Difficile, ou une protection existe déjà | Gêne limitée, peu d'information utile |
| 2 | Possible, sous conditions | Données techniques ou personnelles limitées, service dégradé |
| 3 | Facile, avec un simple client HTTP | Documents ou comptes compromis |

| Score | Priorité |
|---|---|
| 6 à 9 | Haute |
| 3 à 4 | Moyenne |
| 1 à 2 | Basse |

## 5. Matrice des menaces

P = probabilité, I = impact. La colonne « VULN » renvoie aux commentaires du code. Un tiret
signale une menace qui n'y est pas annotée. VULN-04 n'existe pas dans le code de la v1.

| Id | STRIDE | Cible | Menace | Actif | P | I | Score | Priorité | VULN |
|---|---|---|---|---|---|---|---|---|---|
| T-01 | I | S5, P4 | Lire le document d'un autre en changeant l'`id` (IDOR/BOLA) | A1 | 3 | 3 | 9 | Haute | 01 |
| T-02 | T | S6, S7, P4 | Modifier ou supprimer le document d'un autre (IDOR/BOLA) | A1 | 3 | 3 | 9 | Haute | 01 |
| T-03 | E | S8, P5 | Lister les comptes avec un simple compte USER | A2 | 3 | 2 | 6 | Haute | 02 |
| T-04 | T, I | S3, F8 | Injecter du SQL dans la recherche pour lire d'autres données | A1, A2, A3 | 3 | 3 | 9 | Haute | 03 |
| T-05 | S, E | S11, D4 | Fabriquer un jeton ADMIN avec la clé connue | A5, A4 | 3 | 3 | 9 | Haute | 05 |
| T-06 | S | S11, D3 | Réutiliser un jeton volé, même après la déconnexion | A4 | 2 | 3 | 6 | Haute | 05 |
| T-07 | S | S2, P3 | Trouver un mot de passe par force brute | A2, A1 | 3 | 3 | 9 | Haute | 06 |
| T-08 | S, E | S2, S15 | Se connecter avec le compte administrateur de démonstration | A1, A2 | 3 | 3 | 9 | Haute | — |
| T-09 | I | S1, S2 | Savoir si un e-mail possède un compte | A2 | 3 | 1 | 3 | Moyenne | — |
| T-10 | T, I | S4, S6, S13 | XSS stockée : faire exécuter un script par l'interface et voler le jeton | A4, A1 | 1 | 3 | 3 | Moyenne | — |
| T-11 | I | S12, P2 | Lire l'API depuis un site malveillant (CORS ouvert) | A7, A2 | 2 | 2 | 4 | Moyenne | 07 |
| T-12 | I | S9, P6 | Lire la configuration technique par Actuator | A7, A6 | 3 | 2 | 6 | Haute | 07 |
| T-13 | I | S3, S5 | Obtenir des détails internes par les messages d'erreur | A7 | 3 | 2 | 6 | Haute | 07 |
| T-14 | T | S9, P6 | Changer le niveau de journalisation sans être connecté | A8, A7 | 2 | 2 | 4 | Moyenne | 07 |
| T-15 | I, T | P2, S13 | Profiter de l'absence d'en-têtes de sécurité (cache, cadre, type de contenu) | A1 | 1 | 2 | 2 | Basse | 07 |
| T-16 | R | P3, P4 | Nier une suppression, une modification ou une connexion | A8 | 3 | 2 | 6 | Haute | — |
| T-17 | D | S3, S4 | Saturer la base et la liste avec un très grand nombre de documents | A7 | 2 | 2 | 4 | Moyenne | — |
| T-18 | D | S1, S2 | Saturer le processeur par des appels répétés à BCrypt | A7 | 2 | 2 | 4 | Moyenne | — |
| T-19 | I | F3, F4 | Intercepter mots de passe et jetons, transmis en HTTP | A4, A1 | 1 | 3 | 3 | Moyenne | — |
| T-20 | I | S10, P6 | Cartographier l'API avec la documentation publique | A7 | 2 | 1 | 2 | Basse | — |
| T-21 | E | S11, P4 | Garder des droits ADMIN après un changement de rôle | A2, A1 | 1 | 2 | 2 | Basse | — |
| T-22 | E | S14, F8 | Étendre une injection SQL grâce au compte de base trop puissant | A6, A1, A3 | 2 | 3 | 6 | Haute | — |

### Justification et preuve dans le code

| Id | Élément réel | Pourquoi ce score |
|---|---|---|
| T-01 | `resource/ResourceService.java`, `find` : recherche par `id` seul | Les identifiants se suivent, il suffit de changer un nombre ; un document confidentiel est lu. |
| T-02 | `resource/ResourceService.java`, `update` et `delete` passent par `find` | Même facilité que T-01 ; le document est perdu ou falsifié. |
| T-03 | `config/SecurityConfig.java` : `anyRequest().authenticated()`, sans règle sur `/api/admin/**` | Un compte USER suffit ; la fuite porte sur les e-mails et les rôles, pas sur les documents. |
| T-04 | `resource/ResourceService.java`, `search` : `q` est concaténé dans la requête | Une apostrophe suffit à modifier la requête ; toute la base peut être concernée. |
| T-05 | `config/JwtConfig.java` : clé d'exemple publique écrite dans le code | Il suffit de signer un jeton avec cette clé ; l'attaquant devient n'importe quel compte. |
| T-06 | `auth/TokenService.java` : pas d'`exp` ; `frontend/src/lib/session.ts` : déconnexion locale seulement | Il faut d'abord voler un jeton, mais il donne ensuite accès au compte sans limite de temps. |
| T-07 | `auth/AuthController.java`, `login` : aucune limite d'essais | Un script peut essayer autant de mots de passe qu'il veut ; un succès donne le compte. |
| T-08 | `config/DemoData.java` : compte ADMIN créé si la base est vide, mot de passe dans le code | Il suffit de lire le code ; l'attaquant obtient le rôle le plus élevé. |
| T-09 | `auth/AuthController.java` : réponse 409 à l'inscription ; BCrypt calculé seulement si le compte existe | Une seule requête suffit, mais l'information sert surtout à préparer T-07. |
| T-10 | L'API ne filtre pas le HTML (`resource/ResourceRequest.java`) ; React l'échappe (`frontend/src/pages/document-page.tsx`) | L'échappement de React bloque déjà le cas courant ; s'il était contourné, le jeton serait volé. |
| T-11 | `config/SecurityConfig.java`, `corsConfigurationSource` : toutes les origines, avec `allowCredentials` | La victime doit visiter le site, et son jeton n'est pas envoyé automatiquement (H5) ; les routes publiques restent lisibles. |
| T-12 | `application.yml` : `include: "*"` ; `config/SecurityConfig.java` : `/actuator/**` public | Une simple URL suffit ; les valeurs sont masquées par défaut, mais la structure interne est visible. |
| T-13 | `application.yml` : `include-stacktrace: always`, `include-message: always` | Une erreur est facile à provoquer ; elle révèle des classes et du SQL, utiles pour T-04. |
| T-14 | `/actuator/loggers` exposé et public, CSRF désactivé | L'écriture semble possible d'après la configuration, à confirmer ; l'effet est de masquer ou de gonfler les journaux. |
| T-15 | `config/SecurityConfig.java` : `headers.disable()` | Il faut une autre faille ou un accès au poste ; l'effet reste limité, car l'API renvoie du JSON. |
| T-16 | Aucune journalisation dans `auth/`, `resource/` et `admin/` | L'absence de trace est certaine à chaque action ; on ne peut pas enquêter, mais rien n'est directement volé. |
| T-17 | `resource/ResourceService.java`, `list` sans pagination ; aucun quota | Il faut créer beaucoup de documents ; le service ralentit sans perte de données. |
| T-18 | `config/SecurityConfig.java` : BCrypt, coûteux par conception ; aucune limite de requêtes | Il faut envoyer un volume important ; le service ralentit sans perte de données. |
| T-19 | `frontend/src/lib/api.ts` : adresse en `http://` ; aucun TLS dans `application.yml` | Le trafic ne quitte pas la machine, donc l'écoute est difficile ; elle donnerait les identifiants. |
| T-20 | `config/SecurityConfig.java` : `/v3/api-docs/**` et `/swagger-ui/**` publics | La documentation aide un attaquant sans donner d'accès ; elle ne contient aucun secret. |
| T-21 | `resource/ResourceController.java`, `list` : le rôle est lu dans le jeton | Aucune fonction ne change un rôle en v1 ; l'effet se limite à la liste des documents. |
| T-22 | `docker-compose.yml` : l'API utilise `POSTGRES_USER`, superutilisateur dans l'image officielle | Il faut d'abord réussir T-04 ; les droits du compte ne limitent alors plus rien. |

## 6. Scénarios prioritaires et traçabilité

### Scénario 1 : lire et détruire les documents d'autrui (T-01, T-02)

1. L'attaquant crée un compte USER.
2. Il crée un document et note son `id`.
3. Il appelle `GET /api/resources/{id}` avec des valeurs voisines et lit les documents des autres.
4. Il peut les modifier avec `PUT` ou les supprimer avec `DELETE`.

**Protection prévue :** vérifier dans `ResourceService` que l'appelant est le propriétaire ou un
ADMIN, et répondre 404 sinon.

### Scénario 2 : vider la base par la recherche (T-04, T-13, T-22)

1. L'attaquant cherche un texte contenant une apostrophe et provoque une erreur.
2. Le message d'erreur détaillé lui montre comment la requête est construite.
3. Il adapte `q` pour retirer le filtre sur le propriétaire, puis pour viser d'autres tables.

**Protection prévue :** requête paramétrée, erreurs génériques, compte de base aux droits réduits.

### Scénario 3 : devenir administrateur avec un faux jeton (T-05)

1. L'attaquant lit la clé dans le code, ou reconnaît une clé d'exemple publique.
2. Il signe un jeton avec le `role` ADMIN et l'identifiant de son choix.
3. L'API accepte la signature et lui montre tous les documents.

**Protection prévue :** clé aléatoire lue dans `JWT_SECRET`, démarrage refusé si elle est absente
ou trop courte. Cette variable existe dans `.env.example`, mais la v1 ne l'utilise pas.

### Scénario 4 : prendre un compte par force brute (T-09, T-07)

1. L'attaquant teste des e-mails à l'inscription : une réponse 409 confirme un compte.
2. Il essaie une liste de mots de passe courants sur `POST /api/auth/login`.
3. Rien ne le ralentit et rien n'est journalisé (T-16).

**Protection prévue :** limiter les essais par compte et par adresse, répondre 429 au-delà.

### Scénario 5 : entrer avec le compte de démonstration (T-08)

1. L'attaquant lit `DemoData.java`.
2. Il se connecte avec le compte administrateur, créé automatiquement sur une base vide.

**Protection prévue :** ne créer ces comptes que dans un profil Spring de démonstration, désactivé
par défaut.

### Scénario 6 : préparer une attaque sans compte (T-12, T-14)

1. L'attaquant ouvre `/actuator` et lit la liste des endpoints.
2. Il consulte les routes, les composants et les noms de propriétés.
3. Il tente de changer le niveau des journaux.

**Protection prévue :** n'exposer que `health`, et réserver le reste au rôle ADMIN.

### Scénario 7 : supprimer sans laisser de trace (T-16)

1. Un utilisateur supprime un document, le sien ou celui d'un autre (T-02).
2. Le propriétaire signale la perte.
3. Aucune trace ne permet de savoir qui a agi ni quand.

**Protection prévue :** journaliser connexions, refus d'accès, modifications et suppressions, sans
mot de passe, jeton ni contenu de document.

### Tests

Chaque test se joue deux fois, avec les comptes de démonstration : avant correction (preuve dans
`security-results/before/`) puis après (`security-results/after/`).

| Id | Test | Résultat attendu après correction |
|---|---|---|
| V-01 | Bob lit un document d'Alice par son `id` | 404, aucun contenu |
| V-02 | Bob modifie puis supprime un document d'Alice | 404, document inchangé |
| V-03 | Alice appelle `GET /api/admin/users` | 403 ; l'ADMIN obtient 200 |
| V-04 | Recherche avec une apostrophe, puis avec une condition SQL | 200, seulement les documents de l'appelant |
| V-05 | Jeton ADMIN signé avec l'ancienne clé | 401 |
| V-06 | Jeton expiré, puis jeton utilisé après déconnexion | 401 dans les deux cas |
| V-07 | Série de connexions avec un mauvais mot de passe | 429 après le seuil choisi |
| V-08 | Connexion au compte administrateur de démonstration, profil par défaut et base vide | 401 |
| V-09 | Comparer les réponses et les durées pour un e-mail connu et un inconnu | Aucune différence exploitable |
| V-10 | Document contenant une balise HTML et un gestionnaire d'événement | Texte affiché, aucun script exécuté |
| V-11 | Requête avec une origine inconnue, puis avec `http://localhost:5173` | En-tête CORS absent, puis présent |
| V-12 | Appels anonymes à `/actuator/env` et `/actuator/health` | 401, puis 200 sans détail |
| V-13 | Provoquer une erreur 400, 404 et 500 | Message générique, ni pile d'appels, ni classe, ni SQL |
| V-14 | `POST` anonyme sur `/actuator/loggers/{nom}` | 401, niveau inchangé |
| V-15 | Lire les en-têtes de réponse | `nosniff`, `no-store` et protection contre l'inclusion en cadre présents |
| V-16 | Connexion échouée, accès refusé, puis suppression | Trois traces : qui, quoi, quand, résultat ; aucun secret |
| V-17 | Lister un compte qui possède de nombreux documents | Réponse paginée ; création refusée au-delà du quota |
| V-18 | Nombreuses inscriptions et connexions en peu de temps, volume limité | 429 après le seuil choisi |
| V-19 | Vérifier le protocole de l'API | HTTPS, ou risque accepté pour l'usage local |
| V-20 | Appel anonyme à `/v3/api-docs` | 401 ou 404 hors du profil de développement |
| V-21 | Passer un ADMIN en USER en base, puis réutiliser son jeton | Droits ADMIN refusés |
| V-22 | Lire les droits du compte de base utilisé par l'API | Pas superutilisateur, droits limités aux deux tables |
| V-23 | Titre vide, titre de plus de 200 caractères, `id` non numérique | 400 dans les trois cas, sans détail interne |
| V-24 | Inscription avec un mot de passe trop court, puis très courant ; lecture du format stocké | Refus dans les deux cas ; seul un hachage est stocké |

V-23 et V-24 complètent la modélisation pour couvrir les parties 5.3 et 5.4 de l'énoncé. Ils ne sont
rattachés à aucune menace T-xx. Exigences ASVS : V2.2.1 pour V-23 ; V6.2.1, V6.2.4 et V11.4.2 pour V-24.

### Traçabilité

Toutes les protections sont **prévues**, sauf l'échappement de React (T-10), déjà en place. Le score
résiduel reste vide tant qu'aucune preuve n'existe.

| Menace | Protection | Test | ASVS 5.0.0 | Statut | Score résiduel |
|---|---|---|---|---|---|
| T-01 | Contrôle du propriétaire en lecture | V-01 | V8.2.2 | À tester | |
| T-02 | Contrôle du propriétaire en écriture | V-02 | V8.2.2 | À tester | |
| T-03 | Rôle ADMIN exigé sur `/api/admin/**` | V-03 | V8.2.1 | À tester | |
| T-04 | Requête paramétrée | V-04 | V1.2.4 | À tester | |
| T-05 | Clé aléatoire hors du code | V-05 | V13.3.1 | À tester | |
| T-06 | Expiration courte et révocation à la déconnexion | V-06 | V7.4.1, V7.3.2, V9.2.1 | À tester | |
| T-07 | Limitation des essais | V-07 | V6.3.1 | À tester | |
| T-08 | Comptes de démonstration dans un profil dédié | V-08 | V6.3.2 | À tester | |
| T-09 | Réponses et durées identiques | V-09 | V6.3.8 | À tester | |
| T-10 | Échappement de React (en place) et CSP (prévue) | V-10 | V3.2.2, V3.4.3 | À tester | |
| T-11 | Liste d'origines autorisées | V-11 | V3.4.2 | À tester | |
| T-12 | Seul `health` est public | V-12 | V13.4.5 | À tester | |
| T-13 | Messages d'erreur génériques | V-13 | V16.5.1 | À tester | |
| T-14 | `loggers` non exposé ou réservé à l'ADMIN | V-14 | V13.4.5, V8.2.1 | À tester | |
| T-15 | En-têtes de sécurité réactivés | V-15 | V3.4.4, V3.4.6, V14.3.2 | À tester | |
| T-16 | Journal des événements de sécurité | V-16 | V16.3.1, V16.3.2, V16.3.3 | À tester | |
| T-17 | Pagination et quota | V-17 | V2.4.1 | À tester | |
| T-18 | Limitation du nombre de requêtes | V-18 | V2.4.1 | À tester | |
| T-19 | TLS, ou risque accepté en local | V-19 | V12.2.1 | À tester | |
| T-20 | Documentation limitée au développement | V-20 | V13.4.5 | À tester | |
| T-21 | Rôle relu en base | V-21 | V8.3.2 | À tester | |
| T-22 | Compte de base dédié aux droits réduits | V-22 | V13.2.2, V13.2.3 | À tester | |

### Exigences ASVS citées

Résumés en français du texte officiel, lu le 29 décembre 2026 :
[OWASP ASVS 5.0.0, version anglaise](https://github.com/OWASP/ASVS/tree/v5.0.0/5.0/docs_en).

| Exigence | Niveau | Résumé |
|---|---|---|
| V1.2.4 | 1 | Protéger les requêtes de base de données contre l'injection, par exemple avec des paramètres |
| V2.2.1 | 1 | Valider les entrées selon la structure et les limites attendues |
| V2.4.1 | 2 | Limiter les appels automatisés excessifs |
| V3.2.2 | 1 | Afficher le texte avec des fonctions sûres, sans l'interpréter comme du HTML |
| V3.4.2 | 1 | Origine CORS fixe ou vérifiée dans une liste de confiance |
| V3.4.3 | 2 | Envoyer une politique CSP |
| V3.4.4 | 2 | Envoyer `X-Content-Type-Options: nosniff` |
| V3.4.6 | 2 | Interdire par défaut l'inclusion en cadre avec `frame-ancestors` |
| V6.2.1 | 1 | Exiger au moins 8 caractères pour un mot de passe |
| V6.2.4 | 1 | Refuser les mots de passe les plus courants |
| V6.3.1 | 1 | Empêcher la force brute et le bourrage d'identifiants |
| V6.3.2 | 1 | Aucun compte par défaut actif |
| V6.3.8 | 3 | Ne pas laisser deviner quels comptes existent, y compris à l'inscription |
| V7.3.2 | 2 | Fixer une durée de session maximale |
| V7.4.1 | 1 | Rendre la session inutilisable après la déconnexion ou l'expiration |
| V8.2.1 | 1 | Réserver chaque fonction aux personnes autorisées |
| V8.2.2 | 1 | Réserver chaque donnée aux personnes autorisées (IDOR, BOLA) |
| V8.3.2 | 3 | Appliquer immédiatement un changement de droits |
| V9.2.1 | 1 | Refuser un jeton hors de sa période de validité |
| V11.4.2 | 2 | Stocker les mots de passe avec une fonction de hachage adaptée et coûteuse |
| V12.2.1 | 1 | Utiliser TLS entre le client et les services exposés à l'extérieur |
| V13.2.2 | 2 | Donner aux comptes techniques les droits minimaux |
| V13.2.3 | 2 | Ne pas utiliser d'identifiants par défaut entre services |
| V13.3.1 | 2 | Gérer les secrets hors du code source, avec une solution dédiée |
| V13.4.5 | 2 | Ne pas exposer la documentation et la supervision sans le vouloir |
| V14.3.2 | 2 | Empêcher la mise en cache des données sensibles |
| V16.3.1 | 2 | Journaliser les authentifications, réussies ou non |
| V16.3.2 | 2 | Journaliser les refus d'accès |
| V16.3.3 | 2 | Journaliser les événements de sécurité définis et les tentatives de contournement |
| V16.5.1 | 2 | Renvoyer un message générique en cas d'erreur |

Lire la clé JWT dans `.env` la sort du code, mais ne suffit pas à satisfaire entièrement V13.3.1,
qui demande une solution de gestion des secrets.

## 7. Risques résiduels, relecture et historique

### Risques résiduels attendus

Ces risques devraient rester après les corrections. Leur score sera fixé après les tests.

| Risque | Menace | Position proposée |
|---|---|---|
| Trafic en HTTP | T-19 | Accepté : usage local uniquement |
| Jeton lisible par un script, car gardé dans `sessionStorage` | T-10, T-06 | Réduit par la CSP et une expiration courte |
| Secrets dans un fichier `.env` local | T-05, T-22 | Accepté pour un projet pédagogique, `.env` est ignoré par Git |
| Pas d'authentification à plusieurs facteurs | T-07 | Accepté, hors du périmètre |
| L'ancienne clé JWT et les mots de passe de démonstration restent dans l'historique Git | T-05, T-08 | Accepté s'ils ne servent plus |

### Checklist de relecture

- [ ] Chaque endpoint du code figure dans les surfaces d'attaque.
- [ ] Les 6 lettres STRIDE sont couvertes.
- [ ] Chaque score est égal à P × I et sa justification est comprise.
- [ ] Chaque menace haute a une protection et un test.
- [ ] Aucun statut n'a changé sans preuve dans `security-results/`.
- [ ] Aucun secret, jeton ou donnée personnelle réelle n'apparaît.
- [ ] Aucun identifiant existant n'a été renuméroté.
- [ ] Le document a été relu par les deux membres.

### Historique

| Version | Date | Changement |
|---|---|---|
| 1.0 | 29 décembre 2026 | Première modélisation, sur la v1 vulnérable |
| 1.1 | 29 décembre 2026 | Ajout des tests V-23 et V-24 et de leurs exigences ASVS |
