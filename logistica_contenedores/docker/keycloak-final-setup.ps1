# Script FINAL para configurar Keycloak desde cero (LIMPIO)

$KEYCLOAK_URL = "http://localhost:9090"
$REALM_NAME = "contenedores"

Write-Host "============================================" -ForegroundColor Cyan
Write-Host " Configuración COMPLETA de Keycloak"  -ForegroundColor Cyan
Write-Host " (Eliminando y recreando todo)" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# Obtener token admin
$adminBody = @{
    username = "admin"
    password = "admin"
    grant_type = "password"
    client_id = "admin-cli"
}

$token = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" `
    -Method Post -Body $adminBody -ContentType "application/x-www-form-urlencoded").access_token

$headers = @{
    Authorization = "Bearer $token"
    "Content-Type" = "application/json"
}

# 1. Eliminar realm si existe
Write-Host "[1/5] Eliminando realm existente (si existe)..." -ForegroundColor Yellow
try {
    Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME" -Method Delete -Headers $headers | Out-Null
    Write-Host "  Realm eliminado" -ForegroundColor Green
    Start-Sleep -Seconds 2
} catch {
    Write-Host "  Realm no existía" -ForegroundColor Yellow
}

# 2. Crear realm
Write-Host "[2/5] Creando realm nuevo..." -ForegroundColor Yellow
$realmConfig = @{
    realm = $REALM_NAME
    enabled = $true
    displayName = "Logística de Contenedores"
    accessTokenLifespan = 3600
} | ConvertTo-Json

Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms" `
    -Method Post -Body $realmConfig -Headers $headers | Out-Null

Write-Host "  Realm creado" -ForegroundColor Green

# 3. Crear roles
Write-Host "[3/5] Creando roles..." -ForegroundColor Yellow
$roles = @("CLIENTE", "OPERADOR", "TRANSPORTISTA")

foreach ($roleName in $roles) {
    $roleConfig = "{`"name`":`"$roleName`"}"
    
    Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/roles" `
        -Method Post -Body $roleConfig -Headers $headers | Out-Null
    
    Write-Host "  Rol '$roleName' creado" -ForegroundColor Green
}

# 4. Crear cliente
Write-Host "[4/5] Creando cliente OAuth2..." -ForegroundColor Yellow
$clientConfig = @{
    clientId = "microservices-client"
    enabled = $true
    publicClient = $false
    directAccessGrantsEnabled = $true
    standardFlowEnabled = $true
    redirectUris = @("*")
    webOrigins = @("*")
} | ConvertTo-Json

Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients" `
    -Method Post -Body $clientConfig -Headers $headers | Out-Null

$clients = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients?clientId=microservices-client" `
    -Method Get -Headers $headers

$clientSecret = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients/$($clients[0].id)/client-secret" `
    -Method Get -Headers $headers).value

Write-Host "  Cliente creado" -ForegroundColor Green

# 5. Crear usuarios
Write-Host "[5/5] Creando usuarios..." -ForegroundColor Yellow

$users = @(
    @{username = "operador1"; password = "operador123"; roles = @("OPERADOR")},
    @{username = "cliente1"; password = "cliente123"; roles = @("CLIENTE")},
    @{username = "transportista1"; password = "transportista123"; roles = @("TRANSPORTISTA")}
)

foreach ($user in $users) {
    $userPayload = @{
        username = $user.username
        enabled = $true
        emailVerified = $true
        email = "$($user.username)@test.com"
    } | ConvertTo-Json
    
    Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users" `
        -Method Post -Body $userPayload -Headers $headers | Out-Null
    
    $createdUsers = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users?username=$($user.username)&exact=true" `
        -Method Get -Headers $headers
    
    $userId = $createdUsers[0].id
    
    # Establecer contraseña
    $credentialPayload = "{`"type`":`"password`",`"value`":`"$($user.password)`",`"temporary`":false}"
    
    Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users/$userId/reset-password" `
        -Method Put -Body $credentialPayload -Headers $headers | Out-Null
    
    # Asignar roles
    foreach ($roleName in $user.roles) {
        $role = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/roles/$roleName" `
            -Method Get -Headers $headers
        
        $roleMappingJson = "[{`"id`":`"$($role.id)`",`"name`":`"$roleName`"}]"
        
        Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users/$userId/role-mappings/realm" `
            -Method Post -Body $roleMappingJson -Headers $headers | Out-Null
    }
    
    Write-Host "  Usuario '$($user.username)' creado con roles: $($user.roles -join ', ')" -ForegroundColor Green
}

# 6. Probar autenticación
Write-Host ""
Write-Host "Probando autenticación..." -ForegroundColor Cyan
$testBody = @{
    username = "operador1"
    password = "operador123"
    grant_type = "password"
    client_id = "microservices-client"
    client_secret = $clientSecret
}

try {
    $testResponse = Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/$REALM_NAME/protocol/openid-connect/token" `
        -Method Post -Body $testBody -ContentType "application/x-www-form-urlencoded"
    
    Write-Host ""
    Write-Host "============================================" -ForegroundColor Green
    Write-Host " CONFIGURACIÓN EXITOSA!" -ForegroundColor Green
    Write-Host "============================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "Client ID: microservices-client" -ForegroundColor Cyan
    Write-Host "Client Secret: $clientSecret" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Usuarios creados:" -ForegroundColor Cyan
    Write-Host "  - operador1 / operador123 (OPERADOR)" -ForegroundColor White
    Write-Host "  - cliente1 / cliente123 (CLIENTE)" -ForegroundColor White
    Write-Host "  - transportista1 / transportista123 (TRANSPORTISTA)" -ForegroundColor White
    Write-Host ""
    Write-Host "Token de prueba obtenido exitosamente!" -ForegroundColor Green
    Write-Host "Access Token (primeros 100 caracteres):" -ForegroundColor Yellow
    Write-Host $testResponse.access_token.Substring(0, 100) -ForegroundColor White
    Write-Host ""
    
    # Guardar client secret
    $clientSecret | Out-File -FilePath "keycloak-client-secret.txt" -Encoding UTF8 -NoNewline
    Write-Host "Client secret guardado en: keycloak-client-secret.txt" -ForegroundColor Yellow
    Write-Host ""
    
    # Actualizar script de prueba
    $testScriptContent = Get-Content "test-keycloak-token.ps1" -Raw
    $testScriptContent = $testScriptContent -replace '\$CLIENT_SECRET = ".*"', "`$CLIENT_SECRET = `"$clientSecret`""
    $testScriptContent | Out-File -FilePath "test-keycloak-token.ps1" -Encoding UTF8
    Write-Host "Script test-keycloak-token.ps1 actualizado automáticamente" -ForegroundColor Yellow
    Write-Host ""
    
} catch {
    Write-Host ""
    Write-Host "ERROR: No se pudo obtener token" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $errorBody = $reader.ReadToEnd()
        Write-Host "Detalles: $errorBody" -ForegroundColor Red
    }
}
