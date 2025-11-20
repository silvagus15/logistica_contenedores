# Script para crear usuarios en Keycloak con roles asignados

$KEYCLOAK_URL = "http://localhost:9090"
$ADMIN_USER = "admin"
$ADMIN_PASSWORD = "admin"
$REALM_NAME = "contenedores"

Write-Host "Configurando usuarios en Keycloak..." -ForegroundColor Cyan

# Obtener token de admin
$body = @{
    username = $ADMIN_USER
    password = $ADMIN_PASSWORD
    grant_type = "password"
    client_id = "admin-cli"
}

$token = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" `
    -Method Post -Body $body -ContentType "application/x-www-form-urlencoded").access_token

$headers = @{
    Authorization = "Bearer $token"
    "Content-Type" = "application/json"
}

# Definir usuarios
$users = @(
    @{username = "cliente1"; email = "cliente1@test.com"; password = "cliente123"; firstName = "Cliente"; lastName = "Uno"; roles = @("CLIENTE")},
    @{username = "operador1"; email = "operador1@test.com"; password = "operador123"; firstName = "Operador"; lastName = "Uno"; roles = @("OPERADOR")},
    @{username = "transportista1"; email = "transportista1@test.com"; password = "transportista123"; firstName = "Transportista"; lastName = "Uno"; roles = @("TRANSPORTISTA")},
    @{username = "admin1"; email = "admin1@test.com"; password = "admin123"; firstName = "Admin"; lastName = "Uno"; roles = @("CLIENTE", "OPERADOR", "TRANSPORTISTA")}
)

foreach ($user in $users) {
    Write-Host "Procesando usuario: $($user.username)..." -ForegroundColor Yellow
    
    # Verificar si el usuario ya existe
    try {
        $existingUsers = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users?username=$($user.username)&exact=true" `
            -Method Get -Headers $headers
        
        if ($existingUsers.Count -gt 0) {
            $userId = $existingUsers[0].id
            Write-Host "  Usuario existe, ID: $userId" -ForegroundColor Yellow
            
            # Eliminar required actions
            $updateUser = "{`"requiredActions`":[]}"
            Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users/$userId" `
                -Method Put -Body $updateUser -Headers $headers -ContentType "application/json" | Out-Null
            
            # Actualizar contraseña
            $credentialConfig = "{`"type`":`"password`",`"value`":`"$($user.password)`",`"temporary`":false}"
            Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users/$userId/reset-password" `
                -Method Put -Body $credentialConfig -Headers $headers -ContentType "application/json" | Out-Null
            Write-Host "  Contraseña actualizada" -ForegroundColor Green
        } else {
            # Crear usuario
            $userConfig = "{
                `"username`": `"$($user.username)`",
                `"email`": `"$($user.email)`",
                `"firstName`": `"$($user.firstName)`",
                `"lastName`": `"$($user.lastName)`",
                `"enabled`": true,
                `"emailVerified`": true,
                `"credentials`": [{
                    `"type`": `"password`",
                    `"value`": `"$($user.password)`",
                    `"temporary`": false
                }]
            }"
            
            Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users" `
                -Method Post -Body $userConfig -Headers $headers -ContentType "application/json" | Out-Null
            
            # Obtener el usuario recién creado
            $createdUsers = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users?username=$($user.username)&exact=true" `
                -Method Get -Headers $headers
            $userId = $createdUsers[0].id
            Write-Host "  Usuario creado, ID: $userId" -ForegroundColor Green
        }
        
        # Asignar roles
        foreach ($roleName in $user.roles) {
            # Obtener el role
            $role = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/roles/$roleName" `
                -Method Get -Headers $headers
            
            $roleMapping = "[{`"id`":`"$($role.id)`",`"name`":`"$($role.name)`"}]"
            
            # Asignar rol al usuario
            try {
                Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users/$userId/role-mappings/realm" `
                    -Method Post -Body $roleMapping -Headers $headers -ContentType "application/json" | Out-Null
                Write-Host "  Rol '$roleName' asignado" -ForegroundColor Green
            } catch {
                Write-Host "  Rol '$roleName' ya estaba asignado o error: $_" -ForegroundColor Yellow
            }
        }
        
    } catch {
        Write-Host "  Error: $_" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "Configuración completada!" -ForegroundColor Green
