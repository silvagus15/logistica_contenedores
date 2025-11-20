# Script para ejecutar un microservicio con Java 21
# Uso: .\run-service.ps1 <nombre-servicio>
# Ejemplo: .\run-service.ps1 ms-camiones

param(
    [Parameter(Mandatory=$true)]
    [ValidateSet("api-gateway", "ms-camiones", "ms-clientes", "ms-contenedores", "ms-logistica")]
    [string]$Service
)

Write-Host "Configurando Java 21..." -ForegroundColor Cyan
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:PATH = "C:\Program Files\Java\jdk-21\bin;$env:PATH"

Write-Host "Iniciando $Service..." -ForegroundColor Green
Set-Location $Service

# Configurar timezone UTC para evitar problemas con PostgreSQL
$env:MAVEN_OPTS = "-Duser.timezone=UTC"

mvn spring-boot:run
