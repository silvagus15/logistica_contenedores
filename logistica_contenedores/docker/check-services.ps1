# Script para verificar el estado de todos los servicios
# Uso: .\check-services.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Verificando Estado de Servicios" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Verificar contenedores
Write-Host "1. Estado de contenedores:" -ForegroundColor Yellow
docker-compose ps

Write-Host ""
Write-Host "2. Verificando endpoints HTTP:" -ForegroundColor Yellow
Write-Host ""

$endpoints = @(
    @{Name="API Gateway"; Url="http://localhost:8080/actuator/health"},
    @{Name="ms-camiones"; Url="http://localhost:8083/actuator/health"},
    @{Name="ms-clientes"; Url="http://localhost:8081/actuator/health"},
    @{Name="ms-contenedores"; Url="http://localhost:8082/actuator/health"},
    @{Name="ms-logistica"; Url="http://localhost:8084/actuator/health"}
)

foreach ($endpoint in $endpoints) {
    try {
        $response = Invoke-WebRequest -Uri $endpoint.Url -TimeoutSec 5 -ErrorAction Stop
        if ($response.StatusCode -eq 200) {
            Write-Host "  [OK] $($endpoint.Name) - Status: $($response.StatusCode)" -ForegroundColor Green
        } else {
            Write-Host "  [WARN] $($endpoint.Name) - Status: $($response.StatusCode)" -ForegroundColor Yellow
        }
    } catch {
        Write-Host "  [ERROR] $($endpoint.Name) - No disponible" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "3. Swagger UIs disponibles en:" -ForegroundColor Yellow
Write-Host "  - http://localhost:8080/swagger-ui.html (API Gateway)" -ForegroundColor White
Write-Host "  - http://localhost:8081/swagger-ui.html (ms-clientes)" -ForegroundColor White
Write-Host "  - http://localhost:8082/swagger-ui.html (ms-contenedores)" -ForegroundColor White
Write-Host "  - http://localhost:8083/swagger-ui.html (ms-camiones)" -ForegroundColor White
Write-Host "  - http://localhost:8084/swagger-ui.html (ms-logistica)" -ForegroundColor White
Write-Host ""
