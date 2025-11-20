# Script mejorado para crear usuario completamente funcional
$KEYCLOAK_URL = "http://localhost:9090"

Write-Host "Obteniendo token admin..." -ForegroundColor Yellow
$adminToken = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" `
    -Method Post `
    -Body @{grant_type="password"; client_id="admin-cli"; username="admin"; password="admin"} `
    -ContentType "application/x-www-form-urlencoded").access_token

# Eliminar usuario si existe
Write-Host "Eliminando usuario anterior (si existe)..." -ForegroundColor Yellow
try {
    $existingUser = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users?username=operador1" `
        -Headers @{Authorization="Bearer $adminToken"}
    if ($existingUser.Count -gt 0) {
        $userId = $existingUser[0].id
        Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users/$userId" `
            -Method Delete `
            -Headers @{Authorization="Bearer $adminToken"} | Out-Null
        Write-Host "[OK] Usuario anterior eliminado" -ForegroundColor Green
    }
} catch {}

# Crear usuario nuevo SIN acciones requeridas
Write-Host "Creando usuario operador1..." -ForegroundColor Yellow
$newUser = @{
    username = "operador1"
    enabled = $true
    emailVerified = $true
    requiredActions = @()
} | ConvertTo-Json

Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users" `
    -Method Post `
    -Headers @{Authorization="Bearer $adminToken"; "Content-Type"="application/json"} `
    -Body $newUser | Out-Null

Write-Host "[OK] Usuario creado" -ForegroundColor Green

# Obtener ID del usuario
$user = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users?username=operador1" `
    -Headers @{Authorization="Bearer $adminToken"})[0]
$userId = $user.id

# Configurar password NO temporal
Write-Host "Configurando password..." -ForegroundColor Yellow
$credential = @{
    type = "password"
    value = "12345"
    temporary = $false
} | ConvertTo-Json

Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users/$userId/reset-password" `
    -Method Put `
    -Headers @{Authorization="Bearer $adminToken"; "Content-Type"="application/json"} `
    -Body $credential | Out-Null

Write-Host "[OK] Password configurado" -ForegroundColor Green

# Asignar rol OPERADOR
Write-Host "Asignando rol OPERADOR..." -ForegroundColor Yellow
$role = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/roles/OPERADOR" `
    -Headers @{Authorization="Bearer $adminToken"}

$roleMapping = @(@{
    id = $role.id
    name = $role.name
}) | ConvertTo-Json

Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users/$userId/role-mappings/realm" `
    -Method Post `
    -Headers @{Authorization="Bearer $adminToken"; "Content-Type"="application/json"} `
    -Body $roleMapping | Out-Null

Write-Host "[OK] Rol asignado" -ForegroundColor Green

# Verificar estado final del usuario
Write-Host "`nVerificando configuración..." -ForegroundColor Yellow
$finalUser = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users/$userId" `
    -Headers @{Authorization="Bearer $adminToken"})

Write-Host "  Username: $($finalUser.username)" -ForegroundColor White
Write-Host "  Enabled: $($finalUser.enabled)" -ForegroundColor White
Write-Host "  Email Verified: $($finalUser.emailVerified)" -ForegroundColor White
Write-Host "  Required Actions: $($finalUser.requiredActions -join ', ')" -ForegroundColor White

# Test de login
Write-Host "`nProbando login..." -ForegroundColor Cyan
try {
    $testToken = Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/contenedores/protocol/openid-connect/token" `
        -Method Post `
        -Body @{grant_type="password"; client_id="logistica-app"; username="operador1"; password="12345"} `
        -ContentType "application/x-www-form-urlencoded"
    
    Write-Host "[OK] LOGIN EXITOSO!" -ForegroundColor Green
    Write-Host "Token: $($testToken.access_token.Substring(0,50))..." -ForegroundColor Gray
    $global:TOKEN = $testToken.access_token
} catch {
    Write-Host "[ERROR] Error: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Detalle: $responseBody" -ForegroundColor Red
    }
}
