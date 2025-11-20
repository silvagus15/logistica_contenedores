# run-all.ps1
# Script para iniciar entorno de desarrollo local: levanta docker-compose (Postgres, Keycloak opcional), compila y ejecuta microservicios, y comprueba endpoints.

param(
    [switch]$SkipDocker,
    [switch]$OnlyBuild,
    [int]$WaitSeconds = 6
)

$root = Split-Path -Parent $MyInvocation.MyCommand.Definition
Write-Output "Working folder: $root"

# Force dev profile for the duration of this script so local testing runs without security
$previousProfile = $env:SPRING_PROFILES_ACTIVE
$env:SPRING_PROFILES_ACTIVE = 'dev'

if (-not $SkipDocker) {
    Write-Output "Iniciando docker-compose con SPRING_PROFILES_ACTIVE=dev..."
    Push-Location "$root\docker"
    docker-compose up -d
    Pop-Location
    Start-Sleep -Seconds 8
}

# Función para ejecutar mvn package en un módulo
function Build-Module($module) {
    $modulePath = Join-Path $root $module
    if (Test-Path $modulePath) {
        Write-Output "Compilando $module..."
        Push-Location $modulePath
        # Invoke mvn with arguments as separate tokens to avoid PowerShell parsing issues
        & mvn '-DskipTests' '-Dspring.profiles.active=dev' 'package'
        Pop-Location
    } else {
        Write-Output "Módulo $module no existe en la ruta esperada: $modulePath"
    }
}

# Lista de módulos a construir
$modules = @('ms-clientes','ms-camiones','ms-contenedores','ms-logistica')

if (-not $OnlyBuild) {
    foreach ($m in $modules) { Build-Module $m }
}

if ($OnlyBuild) { Write-Output "Build completado. Salir."; exit 0 }

# Ejecutar jars
foreach ($m in $modules) {
    $target = Join-Path $root ($m + '\target')
    if (Test-Path $target) {
        $jar = Get-ChildItem $target -Filter "*-1.0.0.jar" -File -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($jar) {
            Write-Output "Arrancando $($jar.Name)..."
            Start-Process -FilePath 'java' -ArgumentList "-Dspring.profiles.active=dev -Duser.timezone=America/Argentina/Buenos_Aires -jar $($jar.FullName)" -WorkingDirectory $target -NoNewWindow -PassThru | Out-Null
            Start-Sleep -Seconds $WaitSeconds
        } else {
            Write-Output "No se encontró JAR en $target"
        }
    }
}

# Comprobar health endpoints (lista sencilla)
$healthUrls = @(
    'http://localhost:8080/actuator/health',
    'http://localhost:8081/actuator/health',
    'http://localhost:8082/actuator/health'
)

foreach ($u in $healthUrls) {
    try {
        $r = Invoke-RestMethod -Uri $u -Method GET -TimeoutSec 3
        Write-Output "$u -> OK"
    } catch {
        Write-Output "$u -> NO RESPONDE"
    }
}

Write-Output "Script finalizado. Comprueba procesos y logs si algo falló."

# Restore previous SPRING_PROFILES_ACTIVE if it existed
if ($previousProfile) {
    $env:SPRING_PROFILES_ACTIVE = $previousProfile
} else {
    Remove-Item Env:SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue
}