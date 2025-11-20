# Script para construir y desplegar todos los microservicios en Docker
# Uso: .\docker-build-and-run.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Construyendo Stack de Microservicios" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Configurar Java 21
Write-Host "1. Configurando Java 21..." -ForegroundColor Yellow
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:PATH = "C:\Program Files\Java\jdk-21\bin;$env:PATH"

# Verificar versión de Java
Write-Host "   Verificando version de Java..."
java -version
Write-Host ""

# Compilar todos los proyectos
Write-Host "2. Compilando todos los modulos..." -ForegroundColor Yellow
cd "$PSScriptRoot"
mvn clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "Error en la compilacion!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "   Compilacion exitosa!" -ForegroundColor Green
Write-Host ""

# Detener contenedores existentes
Write-Host "3. Deteniendo contenedores existentes..." -ForegroundColor Yellow
cd "$PSScriptRoot\docker"
docker-compose down

Write-Host ""

# Construir y levantar servicios
Write-Host "4. Construyendo imagenes Docker..." -ForegroundColor Yellow
docker-compose build

if ($LASTEXITCODE -ne 0) {
    Write-Host "Error construyendo imagenes Docker!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "5. Iniciando servicios..." -ForegroundColor Yellow
docker-compose up -d

Write-Host ""
Write-Host "6. Esperando que los servicios esten listos..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  Despliegue Completado!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "Servicios disponibles:" -ForegroundColor Cyan
Write-Host "  - PostgreSQL:      http://localhost:5432" -ForegroundColor White
Write-Host "  - Keycloak:        http://localhost:9090" -ForegroundColor White
Write-Host "  - API Gateway:     http://localhost:8080" -ForegroundColor White
Write-Host "  - ms-camiones:     http://localhost:8083" -ForegroundColor White
Write-Host "  - ms-clientes:     http://localhost:8081" -ForegroundColor White
Write-Host "  - ms-contenedores: http://localhost:8082" -ForegroundColor White
Write-Host "  - ms-logistica:    http://localhost:8084" -ForegroundColor White
Write-Host ""
Write-Host "Ver logs: docker-compose logs -f [servicio]" -ForegroundColor Yellow
Write-Host "Detener:  docker-compose down" -ForegroundColor Yellow
Write-Host ""
