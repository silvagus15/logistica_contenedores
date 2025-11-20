# Script para recrear usuarios en Keycloak correctamente
$ErrorActionPreference = "Stop"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Recreando Usuarios en Keycloak" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Obtener token de administrador
Write-Host "1. Obteniendo token de administrador..." -ForegroundColor Yellow
$tokenResponse = Invoke-RestMethod -Uri "http://localhost:9090/realms/master/protocol/openid-connect/token" `
    -Method Post `
    -Body @{
        username = "admin"
        password = "admin"
        grant_type = "password"
        client_id = "admin-cli"
    } `
    -ContentType "application/x-www-form-urlencoded"

$ADMIN_TOKEN = $tokenResponse.access_token
$headers = @{
    "Authorization" = "Bearer $ADMIN_TOKEN"
    "Content-Type" = "application/json"
}

Write-Host "   Token obtenido exitosamente" -ForegroundColor Green
Write-Host ""

# Obtener IDs de roles
Write-Host "2. Obteniendo IDs de roles..." -ForegroundColor Yellow
$roles = Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/contenedores/roles" -Headers $headers -Method Get
$roleOperador = $roles | Where-Object { $_.name -eq "OPERADOR" }
$roleCliente = $roles | Where-Object { $_.name -eq "CLIENTE" }
$roleTransportista = $roles | Where-Object { $_.name -eq "TRANSPORTISTA" }

Write-Host "   OPERADOR: $($roleOperador.id)" -ForegroundColor Green
Write-Host "   CLIENTE: $($roleCliente.id)" -ForegroundColor Green
Write-Host "   TRANSPORTISTA: $($roleTransportista.id)" -ForegroundColor Green
Write-Host ""

# Eliminar usuarios existentes
Write-Host "3. Eliminando usuarios existentes..." -ForegroundColor Yellow
$existingUsers = Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/contenedores/users" -Headers $headers -Method Get
foreach ($user in $existingUsers) {
    Write-Host "   Eliminando: $($user.username)" -ForegroundColor Gray
    try {
        Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/contenedores/users/$($user.id)" -Headers $headers -Method Delete | Out-Null
    } catch {
        Write-Host "   Error eliminando $($user.username): $_" -ForegroundColor Red
    }
}
Write-Host "   Usuarios eliminados" -ForegroundColor Green
Write-Host ""

# Función para crear usuario completo
function Create-KeycloakUser {
    param(
        [string]$username,
        [string]$password,
        [object]$role
    )
    
    Write-Host "4. Creando usuario: $username" -ForegroundColor Yellow
    
    # Crear usuario
    $userBody = @{
        username = $username
        email = "$username@test.com"
        emailVerified = $true
        enabled = $true
        firstName = $username
        lastName = "Test"
        credentials = @(
            @{
                type = "password"
                value = $password
                temporary = $false
            }
        )
        requiredActions = @()
    } | ConvertTo-Json -Depth 10
    
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:9090/admin/realms/contenedores/users" `
            -Headers $headers `
            -Method Post `
            -Body $userBody `
            -UseBasicParsing
        
        # Obtener ID del usuario creado desde el header Location
        $location = $response.Headers.Location
        $userId = $location.Split('/')[-1]
        
        Write-Host "   Usuario creado: ID=$userId" -ForegroundColor Green
        
        # Asignar rol
        Write-Host "   Asignando rol: $($role.name)" -ForegroundColor Yellow
        $roleBody = @(
            @{
                id = $role.id
                name = $role.name
            }
        ) | ConvertTo-Json -Depth 10 -AsArray
        
        Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/contenedores/users/$userId/role-mappings/realm" `
            -Headers $headers `
            -Method Post `
            -Body $roleBody | Out-Null
        
        Write-Host "   Rol asignado exitosamente" -ForegroundColor Green
        
        # Verificar que no tenga requiredActions
        Write-Host "   Limpiando acciones requeridas..." -ForegroundColor Yellow
        $updateBody = @{
            requiredActions = @()
        } | ConvertTo-Json -Depth 10
        
        Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/contenedores/users/$userId" `
            -Headers $headers `
            -Method Put `
            -Body $updateBody | Out-Null
        
        Write-Host "   Usuario $username configurado completamente" -ForegroundColor Green
        Write-Host ""
        
    } catch {
        Write-Host "   ERROR: $_" -ForegroundColor Red
        Write-Host ""
    }
}

# Crear los 3 usuarios
Create-KeycloakUser -username "operador1" -password "operador123" -role $roleOperador
Create-KeycloakUser -username "cliente1" -password "cliente123" -role $roleCliente
Create-KeycloakUser -username "transportista1" -password "transportista123" -role $roleTransportista

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Usuarios creados exitosamente" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "SIGUIENTE PASO:" -ForegroundColor Yellow
Write-Host "Ejecuta: .\test-keycloak-token.ps1" -ForegroundColor White
Write-Host ""
