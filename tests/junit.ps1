# Backend JUnit tests on a throwaway PostgreSQL database, removed at the end.
# The development database is never used. Passwords are the fictional fixtures of
# backend/src/test/resources/application.properties.
# Usage, from the repository root: .\tests\junit.ps1
param([int]$Port = 5434)
$root = Split-Path -Parent $PSScriptRoot
$name = 'secure-docs-junit'

$fixtures = @{}
foreach ($line in Get-Content "$root/backend/src/test/resources/application.properties") {
    if ($line -match '^\s*(demo\.[\w-]+)\s*=\s*(.+?)\s*$') { $fixtures[$Matches[1]] = $Matches[2] }
}
$settings = @{
    DB_NAME               = 'junit'
    DB_USER               = 'junit'
    DB_PASSWORD           = 'junit-local'
    SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:$Port/junit"
    DEMO_ALICE_PASSWORD   = $fixtures['demo.alice-password']
    DEMO_BOB_PASSWORD     = $fixtures['demo.bob-password']
    DEMO_ADMIN_PASSWORD   = $fixtures['demo.admin-password']
}

docker run -d --rm --name $name -e POSTGRES_DB=junit -e POSTGRES_USER=junit `
    -e POSTGRES_PASSWORD=junit-local -p "127.0.0.1:${Port}:5432" postgres:17-alpine | Out-Null
if ($LASTEXITCODE -ne 0) { Write-Host 'Could not start the test database.'; exit 1 }

$previous = @{}
$code = 1
try {
    # -h 127.0.0.1: the server only listens on TCP once its initialisation is finished
    $ready = $false
    for ($i = 0; $i -lt 60 -and -not $ready; $i++) {
        docker exec $name pg_isready -q -h 127.0.0.1 -U junit -d junit
        $ready = $LASTEXITCODE -eq 0
        if (-not $ready) { Start-Sleep -Seconds 1 }
    }
    if ($ready) {
        foreach ($key in $settings.Keys) {
            $previous[$key] = [Environment]::GetEnvironmentVariable($key)
            [Environment]::SetEnvironmentVariable($key, $settings[$key])
        }
        Push-Location "$root/backend"
        try { .\mvnw.cmd test; $code = $LASTEXITCODE } finally { Pop-Location }
    } else { Write-Host 'The test database did not become ready.' }
} finally {
    foreach ($key in $previous.Keys) { [Environment]::SetEnvironmentVariable($key, $previous[$key]) }
    docker stop $name | Out-Null
}
exit $code
