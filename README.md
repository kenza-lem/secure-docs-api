# Secure Docs API

API REST de gestion de documents confidentiels, développée puis auditée et sécurisée
dans le cadre du module Sécurité des applications (ENSET Mohammedia).

> Projet pédagogique : à exécuter uniquement en local, avec des données fictives.

## Prérequis

- Java 21
- Docker Desktop

## Installation (PowerShell)

1. Copier la configuration, puis remplacer les valeurs `change_me` dans `.env` :

   ```powershell
   Copy-Item .env.example .env
   ```

2. Démarrer la base de données :

   ```powershell
   docker compose up -d --wait
   ```

3. Démarrer l'API :

   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

4. Vérifier : http://localhost:8082/actuator/health doit afficher `UP`.

## Tests

La base de données doit être démarrée.

```powershell
cd backend
.\mvnw.cmd test
```
