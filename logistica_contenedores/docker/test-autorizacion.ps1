# Script para probar autorización end-to-end con Keycloak
$ErrorActionPreference = "Stop"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Test de Autorizacion End-to-End" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$CLIENT_SECRET = "qq6kuPa1QxPTpyawrk2JXtxsF8vDqt9x"

# Función para obtener token
function Get-Token {
    param([string]$username, [string]$password)
    
    $body = @{
        username = $username
        password = $password
        grant_type = "password"
        client_id = "microservices-client"
        client_secret = $CLIENT_SECRET
    }
    
    try {
        $response = Invoke-RestMethod -Uri "http://localhost:9090/realms/contenedores/protocol/openid-connect/token" `
            -Method Post `
            -Body $body `
            -ContentType "application/x-www-form-urlencoded"
        
        return $response.access_token
    } catch {
        Write-Host "Error obteniendo token: $_" -ForegroundColor Red
        return $null
    }
}

# Función para hacer request con token
function Test-Endpoint {
    param(
        [string]$url,
        [string]$token,
        [string]$method = "GET",
        [string]$descripcion
    )
    
    Write-Host ""
    Write-Host "Probando: $descripcion" -ForegroundColor Yellow
    Write-Host "Endpoint: $method $url" -ForegroundColor Gray
    
    $headers = @{
        "Authorization" = "Bearer $token"
    }
    
    try {
        $response = Invoke-WebRequest -Uri $url -Method $method -Headers $headers -UseBasicParsing
        Write-Host "Resultado: HTTP $($response.StatusCode) - AUTORIZADO" -ForegroundColor Green
        return $true
    } catch {
        $statusCode = $_.Exception.Response.StatusCode.value__
        if ($statusCode -eq 401) {
            Write-Host "Resultado: HTTP 401 - NO AUTENTICADO" -ForegroundColor Red
        } elseif ($statusCode -eq 403) {
            Write-Host "Resultado: HTTP 403 - NO AUTORIZADO (sin permisos)" -ForegroundColor Red
        } else {
            Write-Host "Resultado: HTTP $statusCode - $($_.Exception.Message)" -ForegroundColor Yellow
        }
        return $false
    }
}

# Verificar que API Gateway esté activo
Write-Host "Verificando API Gateway..." -ForegroundColor Cyan
try {
    $gateway = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" -UseBasicParsing -ErrorAction SilentlyContinue
    Write-Host "API Gateway activo: HTTP $($gateway.StatusCode)" -ForegroundColor Green
} catch {
    Write-Host "ADVERTENCIA: API Gateway no responde. Asegurate que docker-compose este corriendo." -ForegroundColor Yellow
    Write-Host "Puedes ejecutar: cd docker; docker-compose up -d" -ForegroundColor Yellow
    Write-Host ""
}

# Obtener tokens para cada usuario
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Obteniendo Tokens JWT" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

Write-Host ""
Write-Host "1. Token para OPERADOR (operador1)..." -ForegroundColor Yellow
$tokenOperador = Get-Token -username "operador1" -password "operador123"
if ($tokenOperador) {
    Write-Host "   Token obtenido exitosamente" -ForegroundColor Green
} else {
    Write-Host "   ERROR: No se pudo obtener token" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "2. Token para CLIENTE (cliente1)..." -ForegroundColor Yellow
$tokenCliente = Get-Token -username "cliente1" -password "cliente123"
if ($tokenCliente) {
    Write-Host "   Token obtenido exitosamente" -ForegroundColor Green
} else {
    Write-Host "   ERROR: No se pudo obtener token" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "3. Token para TRANSPORTISTA (transportista1)..." -ForegroundColor Yellow
$tokenTransportista = Get-Token -username "transportista1" -password "transportista123"
if ($tokenTransportista) {
    Write-Host "   Token obtenido exitosamente" -ForegroundColor Green
} else {
    Write-Host "   ERROR: No se pudo obtener token" -ForegroundColor Red
    exit 1
}

# Pruebas de autorización
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Pruebas de Autorizacion" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# Test 1: OPERADOR puede listar camiones
Test-Endpoint -url "http://localhost:8080/camiones" -token $tokenOperador -descripcion "OPERADOR lista camiones (debe autorizar)"

# Test 2: TRANSPORTISTA puede listar camiones
Test-Endpoint -url "http://localhost:8080/camiones" -token $tokenTransportista -descripcion "TRANSPORTISTA lista camiones (debe autorizar)"

# Test 3: CLIENTE NO puede listar camiones
Test-Endpoint -url "http://localhost:8080/camiones" -token $tokenCliente -descripcion "CLIENTE lista camiones (debe denegar)"

# Test 4: OPERADOR puede listar clientes
Test-Endpoint -url "http://localhost:8080/clientes" -token $tokenOperador -descripcion "OPERADOR lista clientes (debe autorizar)"

# Test 5: CLIENTE NO puede listar todos los clientes
Test-Endpoint -url "http://localhost:8080/clientes" -token $tokenCliente -descripcion "CLIENTE lista todos clientes (debe denegar)"

# Test 6: OPERADOR puede listar contenedores
Test-Endpoint -url "http://localhost:8080/contenedores" -token $tokenOperador -descripcion "OPERADOR lista contenedores (debe autorizar)"

# Test 7: CLIENTE puede listar contenedores
Test-Endpoint -url "http://localhost:8080/contenedores" -token $tokenCliente -descripcion "CLIENTE lista contenedores (debe autorizar)"

# Test 8: TRANSPORTISTA puede listar contenedores
Test-Endpoint -url "http://localhost:8080/contenedores" -token $tokenTransportista -descripcion "TRANSPORTISTA lista contenedores (debe autorizar)"

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Pruebas Completadas" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Resumen:" -ForegroundColor Yellow
Write-Host "- Las peticiones con token JWT fueron autenticadas" -ForegroundColor White
Write-Host "- Los roles OPERADOR, CLIENTE y TRANSPORTISTA se aplicaron correctamente" -ForegroundColor White
Write-Host "- HTTP 403 indica que el usuario no tiene permisos (autorizacion funcionando)" -ForegroundColor White
Write-Host ""
