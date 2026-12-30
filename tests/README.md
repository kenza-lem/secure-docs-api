# Scripts de test

À lancer depuis la racine du dépôt, uniquement sur l'application locale et avec des
données fictives. Les sorties vont dans `tests/resultats/`, ignoré par Git : les preuves
de l'audit, dans `security-results/`, ne sont donc jamais écrasées.

| Test | Commande | Prérequis |
|---|---|---|
| Tests automatiques de l'API (JUnit) | `.\tests\junit.ps1` | Java 21, Docker |
| Tests de l'interface | `cd frontend; npm test` | `npm install` |
| Analyse statique (Semgrep 1.189.0) | `.\tests\semgrep.ps1` | Docker |
| Tests du contrat OpenAPI (Schemathesis) | `.\tests\schemathesis.ps1` | API démarrée, variable `TOKEN` |
| Analyse dynamique (OWASP ZAP 2.17.1) | voir ci-dessous | API en profil `demo`, interface démarrée |

Si PowerShell bloque les scripts : `powershell -ExecutionPolicy Bypass -File .\tests\semgrep.ps1`.

## Tests de sécurité automatiques

`backend/src/test/java/ma/enset/securedocs/SecurityFixTests.java` rejoue les attaques
corrigées dans la v2. `ApiFunctionalTests.java` vérifie que l'application fonctionne
toujours normalement. Le script `junit.ps1` crée une base PostgreSQL jetable, puis la
supprime : la base de développement n'est pas touchée.

## Schemathesis

**Attention : ce test crée, modifie et supprime des documents.** Utiliser une base de test
ou faire une sauvegarde avant.

```powershell
$compte = @{ email = 'test@example.test'; password = '<mot de passe de test>' } | ConvertTo-Json
$env:TOKEN = (Invoke-RestMethod http://localhost:8082/api/auth/login -Method Post -ContentType 'application/json' -Body $compte).token
.\tests\schemathesis.ps1
```

Le script se termine avec un code d'erreur s'il reste des écarts. Leur nombre dépend du
nombre d'essais générés : sur la v2, le passage de l'audit en a relevé 20 (445 essais) et un
passage de contrôle du 30/12/2026 en a relevé 37 (709 essais), dont les réponses 500 à un
`multipart/form-data` incomplet et les réponses 400 à la méthode `QUERY`. Voir aussi
`security-results/after/schemathesis/notes.md`.

## OWASP ZAP

Les plans sont ceux de l'audit ; seul le dossier du rapport a été remplacé par une variable.
L'analyse active modifie aussi les données. Depuis le dossier d'installation de ZAP :

```powershell
$depot = 'C:/chemin/vers/secure-docs-api'
$env:SECUREDOCS_REPORT_DIR = "$depot/tests/resultats"
.\zap.bat -cmd -autorun "$depot/tests/zap/plan-anonyme.yaml"
```

Pour `plan-authentifie.yaml`, le jeton est ajouté au lancement par la règle *replacer* de
ZAP. Il ne doit jamais être écrit dans un fichier.

## Tests manuels

Les tests Burp Suite sont décrits dans `security-results/before/` (v1) et
`security-results/after/` (v2), un dossier par test (`V-01`, `V-02`, etc.).
