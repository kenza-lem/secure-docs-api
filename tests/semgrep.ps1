# Static analysis of the backend with Semgrep (same version and rules as the audit).
# Usage, from the repository root: .\tests\semgrep.ps1
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
New-Item -ItemType Directory -Force "$root/tests/resultats" | Out-Null

docker run --rm -v "${root}:/src" -w /src semgrep/semgrep:1.189.0 `
    semgrep scan --metrics off `
    --config p/java --config p/security-audit --config p/secrets --config p/owasp-top-ten `
    --json-output=tests/resultats/semgrep.json backend/
exit $LASTEXITCODE
