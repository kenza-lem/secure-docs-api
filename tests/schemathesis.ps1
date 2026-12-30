# API tests generated from docs/openapi.json (same options as the audit).
# WARNING: creates, changes and deletes documents. Use a test database only.
# The token is read from the TOKEN environment variable and never written to a file.
# Usage, from the repository root: .\tests\schemathesis.ps1
param([string]$Url = 'http://host.docker.internal:8082')
$ErrorActionPreference = 'Stop'
if (-not $env:TOKEN) { throw 'Set $env:TOKEN to the JWT of a USER test account first.' }
$root = Split-Path -Parent $PSScriptRoot
New-Item -ItemType Directory -Force "$root/tests/resultats" | Out-Null

docker run --rm -v "${root}/docs:/docs:ro" -v "${root}/tests/resultats:/report" `
    schemathesis/schemathesis:stable run /docs/openapi.json --url $Url `
    -H "Authorization: Bearer $env:TOKEN" `
    --max-examples 30 --seed 42 --continue-on-failure `
    --generation-database none --request-timeout 10 --no-color `
    --report junit --report-dir /report
exit $LASTEXITCODE
