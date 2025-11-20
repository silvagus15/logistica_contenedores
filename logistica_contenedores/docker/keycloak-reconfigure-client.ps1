# Script para reconfigurar el cliente OAuth2 en Keycloak

$KEYCLOAK_URL = "http://localhost:9090"
$REALM_NAME = "contenedores"

Write-Host "Reconfigurando cliente OAuth2..." -ForegroundColor Cyan

# Obtener token de admin
$body = @{
    username = "admin"
    password = "admin"
    grant_type = "password"
    client_id = "admin-cli"
}

$token = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" `
    -Method Post -Body $body -ContentType "application/x-www-form-urlencoded").access_token

$headers = @{
    Authorization = "Bearer $token"
    "Content-Type" = "application/json"
}

# Buscar el cliente existente
$clients = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients?clientId=microservices-client" `
    -Method Get -Headers $headers

if ($clients.Count -gt 0) {
    $clientId = $clients[0].id
    Write-Host "Cliente encontrado, eliminando..." -ForegroundColor Yellow
    
    Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients/$clientId" `
        -Method Delete -Headers $headers | Out-Null
    
    Write-Host "Cliente eliminado" -ForegroundColor Green
}

# Crear nuevo cliente con configuración correcta
Write-Host "Creando nuevo cliente..." -ForegroundColor Yellow

$clientConfig = @{
    clientId = "microservices-client"
    name = "Microservices Client"
    enabled = $true
    publicClient = $false
    protocol = "openid-connect"
    standardFlowEnabled = $true
    directAccessGrantsEnabled = $true
    serviceAccountsEnabled = $false
    implicitFlowEnabled = $false
    redirectUris = @("*")
    webOrigins = @("*")
    attributes = @{
        "access.token.lifespan" = "3600"
    }
} | ConvertTo-Json -Depth 10

Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients" `
    -Method Post -Body $clientConfig -Headers $headers -ContentType "application/json" | Out-Null

Write-Host "Cliente creado" -ForegroundColor Green

# Obtener el nuevo cliente
$clients = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients?clientId=microservices-client" `
    -Method Get -Headers $headers

$clientUuid = $clients[0].id

# Generar nuevo secret
$newSecret = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients/$clientUuid/client-secret" `
    -Method Post -Headers $headers

Write-Host ""
Write-Host "Client ID: microservices-client" -ForegroundColor Cyan
Write-Host "Client Secret: $($newSecret.value)" -ForegroundColor Cyan
Write-Host ""

# Probar obtener token
Write-Host "Probando autenticación..." -ForegroundColor Yellow
$testBody = @{
    username = "operador1"
    password = "operador123"
    grant_type = "password"
    client_id = "microservices-client"
    client_secret = $newSecret.value
}

try {
    $testResponse = Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/$REALM_NAME/protocol/openid-connect/token" `
        -Method Post -Body $testBody -ContentType "application/x-www-form-urlencoded"
    
    Write-Host "[OK] Autenticación exitosa!" -ForegroundColor Green
    Write-Host "Access Token: $($testResponse.access_token.Substring(0, 50))..." -ForegroundColor Cyan
} catch {
    Write-Host "[ERROR] Falló la autenticación: $($_.Exception.Message)" -ForegroundColor Red
}
