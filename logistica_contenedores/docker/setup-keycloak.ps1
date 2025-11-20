# Script de configuración automatizada de Keycloak
# Crea realm, cliente, usuarios y roles

$KEYCLOAK_URL = "http://localhost:9090"
$ADMIN_USER = "admin"
$ADMIN_PASS = "admin"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Configuración de Keycloak" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# 1. Obtener token de administrador
Write-Host "`n1. Obteniendo token de administrador..." -ForegroundColor Yellow
$adminToken = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" `
    -Method Post `
    -Body @{
        grant_type = "password"
        client_id = "admin-cli"
        username = $ADMIN_USER
        password = $ADMIN_PASS
    } `
    -ContentType "application/x-www-form-urlencoded").access_token

Write-Host "   [OK] Token obtenido" -ForegroundColor Green

# 2. Crear realm 'contenedores'
Write-Host "`n2. Creando realm 'contenedores'..." -ForegroundColor Yellow
try {
    Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms" `
        -Method Post `
        -Headers @{Authorization = "Bearer $adminToken"; "Content-Type" = "application/json"} `
        -Body (@{
            realm = "contenedores"
            enabled = $true
            displayName = "Logística de Contenedores"
        } | ConvertTo-Json) | Out-Null
    Write-Host "   [OK] Realm creado" -ForegroundColor Green
} catch {
    if ($_.Exception.Response.StatusCode -eq 409) {
        Write-Host "   [INFO] Realm ya existe" -ForegroundColor Yellow
    } else {
        Write-Host "   [ERROR] $($_.Exception.Message)" -ForegroundColor Red
        exit 1
    }
}

# 3. Crear cliente 'logistica-app'
Write-Host "`n3. Creando cliente 'logistica-app'..." -ForegroundColor Yellow
try {
    Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/clients" `
        -Method Post `
        -Headers @{Authorization = "Bearer $adminToken"; "Content-Type" = "application/json"} `
        -Body (@{
            clientId = "logistica-app"
            enabled = $true
            publicClient = $true
            directAccessGrantsEnabled = $true
            serviceAccountsEnabled = $false
            standardFlowEnabled = $true
            redirectUris = @("/*")
            webOrigins = @("/*")
        } | ConvertTo-Json) | Out-Null
    Write-Host "   [OK] Cliente creado" -ForegroundColor Green
} catch {
    if ($_.Exception.Response.StatusCode -eq 409) {
        Write-Host "   [INFO] Cliente ya existe" -ForegroundColor Yellow
    } else {
        Write-Host "   [ERROR] $($_.Exception.Message)" -ForegroundColor Red
    }
}

# 4. Crear roles
Write-Host "`n4. Creando roles..." -ForegroundColor Yellow
$roles = @("OPERADOR", "TRANSPORTISTA", "CLIENTE")
foreach ($role in $roles) {
    try {
        Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/roles" `
            -Method Post `
            -Headers @{Authorization = "Bearer $adminToken"; "Content-Type" = "application/json"} `
            -Body (@{
                name = $role
                description = "Rol $role para sistema de logística"
            } | ConvertTo-Json) | Out-Null
        Write-Host "   [OK] Rol '$role' creado" -ForegroundColor Green
    } catch {
        if ($_.Exception.Response.StatusCode -eq 409) {
            Write-Host "   [INFO] Rol '$role' ya existe" -ForegroundColor Yellow
        } else {
            Write-Host "   [ERROR] Error creando rol '$role': $($_.Exception.Message)" -ForegroundColor Red
        }
    }
}

# 5. Crear usuarios
Write-Host "`n5. Creando usuarios..." -ForegroundColor Yellow
$users = @(
    @{username = "operador1"; password = "12345"; roles = @("OPERADOR")},
    @{username = "transportista1"; password = "12345"; roles = @("TRANSPORTISTA")},
    @{username = "cliente1"; password = "12345"; roles = @("CLIENTE")}
)

foreach ($user in $users) {
    try {
        # Crear usuario
        Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users" `
            -Method Post `
            -Headers @{Authorization = "Bearer $adminToken"; "Content-Type" = "application/json"} `
            -Body (@{
                username = $user.username
                enabled = $true
                credentials = @(@{
                    type = "password"
                    value = $user.password
                    temporary = $false
                })
            } | ConvertTo-Json -Depth 3) | Out-Null
        
        Write-Host "   [OK] Usuario '$($user.username)' creado" -ForegroundColor Green
        
        # Esperar un momento y obtener ID del usuario recién creado
        Start-Sleep -Milliseconds 500
        $userId = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users?username=$($user.username)" `
            -Headers @{Authorization = "Bearer $adminToken"})[0].id
        
        # Asignar roles
        foreach ($roleName in $user.roles) {
            $roleObj = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/roles/$roleName" `
                -Headers @{Authorization = "Bearer $adminToken"}
            
            Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users/$userId/role-mappings/realm" `
                -Method Post `
                -Headers @{Authorization = "Bearer $adminToken"; "Content-Type" = "application/json"} `
                -Body (ConvertTo-Json @($roleObj) -Depth 3) | Out-Null
            
            Write-Host "   [OK] Rol '$roleName' asignado a '$($user.username)'" -ForegroundColor Green
        }
        
    } catch {
        if ($_.Exception.Response.StatusCode -eq 409) {
            Write-Host "   [INFO] Usuario '$($user.username)' ya existe" -ForegroundColor Yellow
        } else {
            Write-Host "   [ERROR] Error creando usuario '$($user.username)': $($_.Exception.Message)" -ForegroundColor Red
        }
    }
}

# 6. Verificar configuración
Write-Host "`n6. Verificando configuración..." -ForegroundColor Yellow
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
    
    Write-Host "   [OK] Login de prueba exitoso" -ForegroundColor Green
    Write-Host "   Token: $($testToken.access_token.Substring(0,50))..." -ForegroundColor Gray
} catch {
    Write-Host "   [ERROR] No se pudo obtener token de prueba" -ForegroundColor Red
    exit 1
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  Configuración completada" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "`nCredenciales:" -ForegroundColor Yellow
Write-Host "  - operador1 / 12345 (OPERADOR)" -ForegroundColor White
Write-Host "  - transportista1 / 12345 (TRANSPORTISTA)" -ForegroundColor White
Write-Host "  - cliente1 / 12345 (CLIENTE)" -ForegroundColor White
Write-Host "`nAcceso a Keycloak Admin:" -ForegroundColor Yellow
Write-Host "  URL: http://localhost:9090" -ForegroundColor White
Write-Host "  Usuario: admin" -ForegroundColor White
Write-Host "  Password: admin" -ForegroundColor White
