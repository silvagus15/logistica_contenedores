# Script para configurar Keycloak automáticamente
# Configura realm, roles, cliente y usuarios de prueba

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Configuración de Keycloak" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$KEYCLOAK_URL = "http://localhost:9090"
$ADMIN_USER = "admin"
$ADMIN_PASSWORD = "admin"
$REALM_NAME = "contenedores"

# Función para obtener token de admin
function Get-AdminToken {
    Write-Host "1. Obteniendo token de administrador..." -ForegroundColor Yellow
    
    $body = @{
        username = $ADMIN_USER
        password = $ADMIN_PASSWORD
        grant_type = "password"
        client_id = "admin-cli"
    }
    
    try {
        $response = Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" `
            -Method Post -Body $body -ContentType "application/x-www-form-urlencoded"
        
        Write-Host "   Token obtenido exitosamente" -ForegroundColor Green
        return $response.access_token
    } catch {
        Write-Host "   Error obteniendo token: $_" -ForegroundColor Red
        exit 1
    }
}

# Función para crear realm
function Create-Realm {
    param($token)
    
    Write-Host ""
    Write-Host "2. Creando realm '$REALM_NAME'..." -ForegroundColor Yellow
    
    $realmConfig = @{
        realm = $REALM_NAME
        enabled = $true
        displayName = "Logística de Contenedores"
        registrationAllowed = $false
        loginWithEmailAllowed = $true
        duplicateEmailsAllowed = $false
        resetPasswordAllowed = $true
        editUsernameAllowed = $false
        accessTokenLifespan = 3600
        ssoSessionIdleTimeout = 1800
        ssoSessionMaxLifespan = 36000
    } | ConvertTo-Json -Depth 10
    
    $headers = @{
        Authorization = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    try {
        Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms" `
            -Method Post -Body $realmConfig -Headers $headers | Out-Null
        Write-Host "   Realm creado exitosamente" -ForegroundColor Green
    } catch {
        if ($_.Exception.Response.StatusCode -eq 409) {
            Write-Host "   Realm ya existe, continuando..." -ForegroundColor Yellow
        } else {
            Write-Host "   Error creando realm: $_" -ForegroundColor Red
        }
    }
}

# Función para crear roles
function Create-Roles {
    param($token)
    
    Write-Host ""
    Write-Host "3. Creando roles..." -ForegroundColor Yellow
    
    $roles = @("CLIENTE", "OPERADOR", "TRANSPORTISTA")
    $headers = @{
        Authorization = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    foreach ($roleName in $roles) {
        $roleConfig = @{
            name = $roleName
            description = "Rol de $roleName para el sistema de logística"
        } | ConvertTo-Json
        
        try {
            Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/roles" `
                -Method Post -Body $roleConfig -Headers $headers | Out-Null
            Write-Host "   Rol '$roleName' creado" -ForegroundColor Green
        } catch {
            if ($_.Exception.Response.StatusCode -eq 409) {
                Write-Host "   Rol '$roleName' ya existe" -ForegroundColor Yellow
            } else {
                Write-Host "   Error creando rol '$roleName': $_" -ForegroundColor Red
            }
        }
    }
}

# Función para crear cliente OAuth2
function Create-Client {
    param($token)
    
    Write-Host ""
    Write-Host "4. Creando cliente OAuth2 'microservices-client'..." -ForegroundColor Yellow
    
    $clientConfig = @{
        clientId = "microservices-client"
        name = "Microservices Client"
        description = "Cliente para los microservicios"
        enabled = $true
        publicClient = $false
        protocol = "openid-connect"
        standardFlowEnabled = $true
        directAccessGrantsEnabled = $true
        serviceAccountsEnabled = $true
        authorizationServicesEnabled = $false
        redirectUris = @("http://localhost:*", "http://127.0.0.1:*")
        webOrigins = @("*")
        attributes = @{
            "access.token.lifespan" = "3600"
        }
    } | ConvertTo-Json -Depth 10
    
    $headers = @{
        Authorization = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    try {
        Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients" `
            -Method Post -Body $clientConfig -Headers $headers | Out-Null
        Write-Host "   Cliente creado exitosamente" -ForegroundColor Green
        
        # Obtener el cliente recién creado para configurar su secret
        $clients = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients?clientId=microservices-client" `
            -Method Get -Headers $headers
        
        $clientUuid = $clients[0].id
        
        # Obtener el secret del cliente
        $secret = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients/$clientUuid/client-secret" `
            -Method Get -Headers $headers
        
        Write-Host "   Client ID: microservices-client" -ForegroundColor Cyan
        Write-Host "   Client Secret: $($secret.value)" -ForegroundColor Cyan
        
        return $secret.value
    } catch {
        if ($_.Exception.Response.StatusCode -eq 409) {
            Write-Host "   Cliente ya existe" -ForegroundColor Yellow
            
            # Obtener el secret del cliente existente
            $clients = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients?clientId=microservices-client" `
                -Method Get -Headers $headers
            
            $clientUuid = $clients[0].id
            $secret = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/clients/$clientUuid/client-secret" `
                -Method Get -Headers $headers
            
            Write-Host "   Client Secret: $($secret.value)" -ForegroundColor Cyan
            return $secret.value
        } else {
            Write-Host "   Error creando cliente: $_" -ForegroundColor Red
        }
    }
}

# Función para crear usuarios
function Create-Users {
    param($token)
    
    Write-Host ""
    Write-Host "5. Creando usuarios de prueba..." -ForegroundColor Yellow
    
    $users = @(
        @{username = "cliente1"; email = "cliente1@test.com"; password = "cliente123"; roles = @("CLIENTE")},
        @{username = "operador1"; email = "operador1@test.com"; password = "operador123"; roles = @("OPERADOR")},
        @{username = "transportista1"; email = "transportista1@test.com"; password = "transportista123"; roles = @("TRANSPORTISTA")},
        @{username = "admin1"; email = "admin1@test.com"; password = "admin123"; roles = @("CLIENTE", "OPERADOR", "TRANSPORTISTA")}
    )
    
    $headers = @{
        Authorization = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    foreach ($user in $users) {
        $userConfig = @{
            username = $user.username
            email = $user.email
            enabled = $true
            emailVerified = $true
            credentials = @(
                @{
                    type = "password"
                    value = $user.password
                    temporary = $false
                }
            )
        } | ConvertTo-Json -Depth 10
        
        try {
            # Crear usuario
            Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users" `
                -Method Post -Body $userConfig -Headers $headers | Out-Null
            
            # Obtener el usuario creado
            $createdUser = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users?username=$($user.username)" `
                -Method Get -Headers $headers
            
            $userId = $createdUser[0].id
            
            # Asignar roles
            foreach ($roleName in $user.roles) {
                # Obtener el role ID
                $role = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/roles/$roleName" `
                    -Method Get -Headers $headers
                
                $roleMapping = "[{`"id`":`"$($role.id)`",`"name`":`"$($role.name)`"}]"
                
                # Asignar rol al usuario
                Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users/$userId/role-mappings/realm" `
                    -Method Post -Body $roleMapping -Headers $headers -ContentType "application/json" | Out-Null
            }
            
            Write-Host "   Usuario '$($user.username)' creado con roles: $($user.roles -join ', ')" -ForegroundColor Green
        } catch {
            if ($_.Exception.Response.StatusCode -eq 409) {
                Write-Host "   Usuario '$($user.username)' ya existe" -ForegroundColor Yellow
            } else {
                Write-Host "   Error creando usuario '$($user.username)': $_" -ForegroundColor Red
            }
        }
    }
}

# Ejecutar configuración
try {
    $token = Get-AdminToken
    Create-Realm -token $token
    Create-Roles -token $token
    $clientSecret = Create-Client -token $token
    Create-Users -token $token
    
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "  Configuración Completada" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "Información de acceso:" -ForegroundColor Cyan
    Write-Host "  - Keycloak Admin: http://localhost:9090/admin" -ForegroundColor White
    Write-Host "  - Realm: $REALM_NAME" -ForegroundColor White
    Write-Host "  - Client ID: microservices-client" -ForegroundColor White
    Write-Host "  - Client Secret: $clientSecret" -ForegroundColor White
    Write-Host ""
    Write-Host "Usuarios de prueba:" -ForegroundColor Cyan
    Write-Host "  - cliente1 / cliente123 (rol: CLIENTE)" -ForegroundColor White
    Write-Host "  - operador1 / operador123 (rol: OPERADOR)" -ForegroundColor White
    Write-Host "  - transportista1 / transportista123 (rol: TRANSPORTISTA)" -ForegroundColor White
    Write-Host "  - admin1 / admin123 (todos los roles)" -ForegroundColor White
    Write-Host ""
    
} catch {
    Write-Host ""
    Write-Host "Error en la configuración: $_" -ForegroundColor Red
    exit 1
}
