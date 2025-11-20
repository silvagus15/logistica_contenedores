# Script completo para configurar Keycloak desde cero
$KEYCLOAK_URL = "http://localhost:9090"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Setup Keycloak - Logística Contenedores" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# 1. Login como admin
Write-Host "[1/6] Obteniendo token de administrador..." -ForegroundColor Yellow
$adminToken = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" `
    -Method Post `
    -Body @{grant_type="password"; client_id="admin-cli"; username="admin"; password="admin"} `
    -ContentType "application/x-www-form-urlencoded").access_token
Write-Host "      OK" -ForegroundColor Green

# 2. Crear realm
Write-Host "[2/6] Creando realm 'contenedores'..." -ForegroundColor Yellow
$realm = @{
    realm = "contenedores"
    enabled = $true
    displayName = "Logística de Contenedores"
    loginWithEmailAllowed = $false
    registrationAllowed = $false
} | ConvertTo-Json

Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms" `
    -Method Post `
    -Headers @{Authorization="Bearer $adminToken"; "Content-Type"="application/json"} `
    -Body $realm | Out-Null
Write-Host "      OK" -ForegroundColor Green

# 3. Crear cliente público
Write-Host "[3/6] Creando cliente 'logistica-app'..." -ForegroundColor Yellow
$client = @{
    clientId = "logistica-app"
    enabled = $true
    publicClient = $true
    directAccessGrantsEnabled = $true
    standardFlowEnabled = $true
    implicitFlowEnabled = $false
    serviceAccountsEnabled = $false
    redirectUris = @("/*")
    webOrigins = @("/*")
    fullScopeAllowed = $true
} | ConvertTo-Json

Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/clients" `
    -Method Post `
    -Headers @{Authorization="Bearer $adminToken"; "Content-Type"="application/json"} `
    -Body $client | Out-Null
Write-Host "      OK" -ForegroundColor Green

# 4. Crear roles
Write-Host "[4/6] Creando roles..." -ForegroundColor Yellow
$roles = @("OPERADOR", "TRANSPORTISTA", "CLIENTE")
foreach ($roleName in $roles) {
    $role = @{name=$roleName} | ConvertTo-Json
    Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/roles" `
        -Method Post `
        -Headers @{Authorization="Bearer $adminToken"; "Content-Type"="application/json"} `
        -Body $role | Out-Null
    Write-Host "      - $roleName" -ForegroundColor Gray
}
Write-Host "      OK" -ForegroundColor Green

# 5. Crear usuarios con credentials
Write-Host "[5/6] Creando usuarios..." -ForegroundColor Yellow

$usuarios = @(
    @{username="operador1"; password="12345"; rol="OPERADOR"}
    @{username="transportista1"; password="12345"; rol="TRANSPORTISTA"}
    @{username="cliente1"; password="12345"; rol="CLIENTE"}
)

foreach ($u in $usuarios) {
    # Crear usuario
    $userData = @{
        username = $u.username
        enabled = $true
        emailVerified = $true
        credentials = @(
            @{
                type = "password"
                value = $u.password
                temporary = $false
            }
        )
    } | ConvertTo-Json -Depth 3
    
    Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users" `
        -Method Post `
        -Headers @{Authorization="Bearer $adminToken"; "Content-Type"="application/json"} `
        -Body $userData | Out-Null
    
    # Obtener ID del usuario
    Start-Sleep -Milliseconds 300
    $userId = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users?username=$($u.username)" `
        -Headers @{Authorization="Bearer $adminToken"})[0].id
    
    # Asignar rol
    $roleData = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/roles/$($u.rol)" `
        -Headers @{Authorization="Bearer $adminToken"}
    
    $roleMapping = @(@{id=$roleData.id; name=$roleData.name}) | ConvertTo-Json
    
    Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users/$userId/role-mappings/realm" `
        -Method Post `
        -Headers @{Authorization="Bearer $adminToken"; "Content-Type"="application/json"} `
        -Body $roleMapping | Out-Null
    
    Write-Host "      - $($u.username) ($($u.rol))" -ForegroundColor Gray
}
Write-Host "      OK" -ForegroundColor Green

# 6. Verificar con login de prueba
Write-Host "[6/6] Verificando configuración..." -ForegroundColor Yellow
try {
    $testToken = Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/contenedores/protocol/openid-connect/token" `
        -Method Post `
        -Body @{
            grant_type = "password"
            client_id = "logistica-app"
            username = "operador1"
            password = "12345"
        } `
        -ContentType "application/x-www-form-urlencoded"
    
    Write-Host "      OK - Login exitoso!" -ForegroundColor Green
    Write-Host "`n========================================" -ForegroundColor Cyan
    Write-Host "  Configuración completada exitosamente" -ForegroundColor Green
    Write-Host "========================================`n" -ForegroundColor Cyan
    
    Write-Host "Token de prueba obtenido:" -ForegroundColor Yellow
    Write-Host "$($testToken.access_token.Substring(0,80))...`n" -ForegroundColor Gray
    
    Write-Host "Usuarios disponibles:" -ForegroundColor Yellow
    Write-Host "  - operador1 / 12345 (OPERADOR)" -ForegroundColor White
    Write-Host "  - transportista1 / 12345 (TRANSPORTISTA)" -ForegroundColor White
    Write-Host "  - cliente1 / 12345 (CLIENTE)`n" -ForegroundColor White
    
    $global:TOKEN = $testToken.access_token
    Write-Host "[INFO] Token guardado en `$global:TOKEN`n" -ForegroundColor Cyan
    
} catch {
    Write-Host "      ERROR" -ForegroundColor Red
    Write-Host "`nError en login de prueba:" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}
