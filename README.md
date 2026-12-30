# Secure Docs API

Application Web de gestion de documents confidentiels (API REST Spring Boot, interface
React, base PostgreSQL), développée puis auditée et sécurisée dans le cadre du module
Sécurité des applications (ENSET Mohammedia).

> Projet pédagogique : à exécuter uniquement en local, avec des données fictives.

## Contenu du dépôt

| Livrable | Emplacement |
|---|---|
| Code source | `backend/` (API), `frontend/` (interface) |
| Configuration | `.env.example`, `docker-compose.yml`, `backend/src/main/resources/` |
| Documentation OpenAPI | `docs/openapi.json` |
| Modélisation des menaces (STRIDE) | `docs/stride.md` |
| Matrice de vérification ASVS | `docs/asvs.md` |
| Rapport technique | `docs/rapport-technique.pdf` |
| Scripts de test | `tests/`, `backend/src/test/`, `frontend/src/App.test.tsx` |
| Résultats d'analyse, avant correction | `security-results/before/` |
| Résultats d'analyse, après correction | `security-results/after/` |

## Versions

- **v1** : version auditée, avant correction (tag `v1`).
- **v2** : version corrigée, présente sur la branche principale.

## Prérequis

- Java 21
- Docker Desktop
- Node.js 22

## Installation (PowerShell)

1. Copier la configuration, puis remplacer les valeurs `change_me` dans `.env` :

   ```powershell
   Copy-Item .env.example .env
   ```

   `JWT_SECRET` doit contenir au moins 32 octets, sinon l'API refuse de démarrer. Pour
   générer une valeur aléatoire :

   ```powershell
   $octets = New-Object byte[] 48
   [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($octets)
   [Convert]::ToBase64String($octets)
   ```

   Le fichier `.env` est ignoré par Git et ne doit jamais être publié.

2. Démarrer la base de données :

   ```powershell
   docker compose up -d --wait
   ```

3. Démarrer l'API :

   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

   Vérifier : http://localhost:8082/actuator/health doit afficher `UP`.

4. Dans un second terminal, démarrer l'interface :

   ```powershell
   cd frontend
   npm install
   npm run dev
   ```

   Ouvrir http://localhost:5173 et créer un compte.

## Mode démonstration (facultatif)

Le profil `demo` active Swagger UI et, **si la base est vide**, crée trois comptes fictifs
(`alice@example.test`, `bob@example.test` et `admin@example.test`). Choisir trois mots de passe de test avant de
démarrer l'API :

```powershell
$env:SPRING_PROFILES_ACTIVE = 'demo'
$env:DEMO_ALICE_PASSWORD = '<mot de passe de test>'
$env:DEMO_BOB_PASSWORD = '<mot de passe de test>'
$env:DEMO_ADMIN_PASSWORD = '<mot de passe de test>'
cd backend
.\mvnw.cmd spring-boot:run
```

Swagger UI : http://localhost:8082/swagger-ui/index.html

Sans ce profil, l'API remplace au démarrage le mot de passe des comptes de démonstration
déjà présents par une valeur aléatoire : ils ne sont alors plus utilisables.

## Tests

Docker doit être démarré. Depuis la racine du dépôt :

```powershell
.\tests\junit.ps1
```

Ce script lance les tests de l'API sur une base jetable, sans toucher à la base de
développement. Si PowerShell le bloque :
`powershell -ExecutionPolicy Bypass -File .\tests\junit.ps1`.

Les autres tests (interface, Semgrep, Schemathesis, OWASP ZAP) sont décrits dans
`tests/README.md`.
