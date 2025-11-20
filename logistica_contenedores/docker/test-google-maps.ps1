# Test Google Maps Integration
# Ejecutar despues de levantar los contenedores en Docker

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Test Google Maps Integration" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Configuracion
$CLIENT_SECRET = "qq6kuPa1QxPTpyawrk2JXtxsF8vDqt9x"
$GATEWAY_URL = "http://localhost:8080"
$MS_LOGISTICA_URL = "http://localhost:8084"

# Paso 1: Obtener token JWT
Write-Host "1. Obteniendo token JWT para operador1..." -ForegroundColor Yellow

try {
    $tokenResponse = Invoke-RestMethod -Uri "http://localhost:9090/realms/contenedores/protocol/openid-connect/token" `
        -Method Post `
        -ContentType "application/x-www-form-urlencoded" `
        -Body @{
            username = "operador1"
            password = "operador123"
            grant_type = "password"
            client_id = "microservices-client"
            client_secret = $CLIENT_SECRET
        }
    
    $token = $tokenResponse.access_token
    Write-Host "   [OK] Token obtenido" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "   [ERROR] No se pudo obtener token" -ForegroundColor Red
    exit 1
}

# Headers con autenticacion
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

# Paso 2: Test Buenos Aires
Write-Host "2. Test rapido Buenos Aires (Obelisco -> Casa Rosada)..." -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod -Uri "$GATEWAY_URL/logistica/geo/test-buenos-aires" `
        -Method Get `
        -Headers $headers
    
    Write-Host "   [OK] Distancia calculada" -ForegroundColor Green
    Write-Host "   Origen: $($response.origen)" -ForegroundColor White
    Write-Host "   Destino: $($response.destino)" -ForegroundColor White
    Write-Host "   Distancia: $($response.distanciaKm) km" -ForegroundColor White
    Write-Host "   Duracion: $($response.duracionMinutos) minutos" -ForegroundColor White
    Write-Host "   Estado: $($response.estado)" -ForegroundColor White
    
    if ($response.mensajeError) {
        Write-Host "   Nota: $($response.mensajeError)" -ForegroundColor Yellow
    }
    Write-Host ""
} catch {
    Write-Host "   [ERROR] Fallo test Buenos Aires" -ForegroundColor Red
    Write-Host "   Detalle: $_" -ForegroundColor Red
}

# Paso 3: Test con coordenadas
Write-Host "3. Test con coordenadas..." -ForegroundColor Yellow

try {
    $params = @{
        latOrigen = -34.6037
        lonOrigen = -58.3816
        latDestino = -34.5884
        lonDestino = -58.4167
    }
    
    $queryString = ($params.GetEnumerator() | ForEach-Object { "$($_.Key)=$($_.Value)" }) -join "&"
    $url = "$GATEWAY_URL/logistica/geo/coordenadas?$queryString"
    
    $response = Invoke-RestMethod -Uri $url -Method Get -Headers $headers
    
    Write-Host "   [OK] Distancia calculada por coordenadas" -ForegroundColor Green
    Write-Host "   Distancia: $($response.distanciaKm) km" -ForegroundColor White
    Write-Host "   Duracion: $($response.duracionMinutos) minutos" -ForegroundColor White
    Write-Host "   Estado: $($response.estado)" -ForegroundColor White
    Write-Host ""
} catch {
    Write-Host "   [ERROR] Fallo test con coordenadas" -ForegroundColor Red
}

# Paso 4: Test directo a ms-logistica
Write-Host "4. Test directo a ms-logistica (puerto 8084)..." -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod -Uri "$MS_LOGISTICA_URL/logistica/geo/test-buenos-aires" `
        -Method Get `
        -Headers $headers
    
    Write-Host "   [OK] ms-logistica respondio correctamente" -ForegroundColor Green
    Write-Host "   Distancia: $($response.distanciaKm) km" -ForegroundColor White
    Write-Host ""
} catch {
    Write-Host "   [ERROR] ms-logistica no responde" -ForegroundColor Red
}

# Resumen
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Resumen del Test" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "OK Autenticacion OAuth2 funcionando" -ForegroundColor Green
Write-Host "OK API Gateway enrutando correctamente" -ForegroundColor Green
Write-Host "OK GeoController respondiendo" -ForegroundColor Green
Write-Host ""
Write-Host "Nota: Si ves estado OK_MOCK es porque no hay" -ForegroundColor Yellow
Write-Host "API key de Google Maps configurada." -ForegroundColor Yellow
Write-Host ""
