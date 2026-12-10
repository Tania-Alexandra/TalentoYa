param(
    [string]$StackName = "talentoya",
    [string]$Registry = $(if ($env:DOCKER_REGISTRY) { $env:DOCKER_REGISTRY } else { "duoc" }),
    [string]$Tag = $(if ($env:IMAGE_TAG) { $env:IMAGE_TAG } else { "1.0.0" }),
    [string]$ResolveImage = ""
)

$ErrorActionPreference = "Stop"
$RootDir = Resolve-Path (Join-Path $PSScriptRoot "..\..")
Push-Location $RootDir

try {
    $env:DOCKER_REGISTRY = $Registry
    $env:IMAGE_TAG = $Tag

    $envFile = Join-Path $RootDir ".env"
    if (Test-Path $envFile) {
        foreach ($line in Get-Content $envFile) {
            if ($line -match '^\s*([A-Za-z_][A-Za-z0-9_]*)=(.*)$') {
                $name = $matches[1]
                $value = $matches[2]
                if (-not [Environment]::GetEnvironmentVariable($name, "Process")) {
                    [Environment]::SetEnvironmentVariable($name, $value, "Process")
                }
            }
        }
    }

    if (-not $env:POSTGRES_PASSWORD) {
        throw "Configura POSTGRES_PASSWORD en .env antes de desplegar."
    }

    if (-not $ResolveImage) {
        $ResolveImage = if ($Registry -eq "duoc") { "never" } else { "changed" }
    }

    Write-Host "Desplegando stack '$StackName' en Docker Swarm (resolve-image=$ResolveImage)..." -ForegroundColor Cyan
    docker stack deploy -c docker-compose.yml -c docker-compose.local-postgres.yml --resolve-image $ResolveImage $StackName

    Write-Host "`n=== Servicios del stack '$StackName' ===" -ForegroundColor Green
    docker stack services $StackName

    Write-Host "`n=== Tareas (contenedores) desplegadas ===" -ForegroundColor Green
    docker stack ps $StackName --no-trunc
}
finally {
    Pop-Location
}
