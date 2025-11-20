# Script para asignar roles a usuarios existentes
$KEYCLOAK_URL = "http://localhost:9090"

# Obtener token
$adminToken = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" `
    -Method Post `
    -Body @{grant_type = "password"; client_id = "admin-cli"; username = "admin"; password = "admin"} `
    -ContentType "application/x-www-form-urlencoded").access_token

Write-Host "Asignando roles..." -ForegroundColor Yellow

# Configuración de usuarios y roles
$userRoles = @{
    "operador1" = @("OPERADOR")
    "transportista1" = @("TRANSPORTISTA")
    "cliente1" = @("CLIENTE")
}

foreach ($username in $userRoles.Keys) {
    # Obtener ID del usuario
    $userList = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users?username=$username" `
        -Headers @{Authorization = "Bearer $adminToken"}
    
    if ($userList.Count -eq 0) {
        Write-Host "Usuario '$username' no encontrado" -ForegroundColor Red
        continue
    }
    
    $userId = $userList[0].id
    
    # Asignar cada rol
    foreach ($roleName in $userRoles[$username]) {
        try {
            $role = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/roles/$roleName" `
                -Headers @{Authorization = "Bearer $adminToken"}
            
            $roleMapping = @(@{
                id = $role.id
                name = $role.name
            })
            
            Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users/$userId/role-mappings/realm" `
                -Method Post `
                -Headers @{Authorization = "Bearer $adminToken"; "Content-Type" = "application/json"} `
                -Body (ConvertTo-Json $roleMapping -Depth 3) | Out-Null
            
            Write-Host "[OK] Rol '$roleName' asignado a '$username'" -ForegroundColor Green
        } catch {
            Write-Host "[ERROR] Error asignando rol '$roleName' a '$username': $($_.Exception.Message)" -ForegroundColor Red
        }
    }
}

Write-Host "`nVerificando con login de prueba..." -ForegroundColor Yellow
$testToken = Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/contenedores/protocol/openid-connect/token" `
    -Method Post `
    -Body @{grant_type = "password"; client_id = "logistica-app"; username = "operador1"; password = "12345"} `
    -ContentType "application/x-www-form-urlencoded"

Write-Host "[OK] Login exitoso! Token obtenido." -ForegroundColor Green
