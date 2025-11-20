# Script simple para verificar y limpiar usuarios en Keycloak

$KEYCLOAK_URL = "http://localhost:9090"
$REALM_NAME = "contenedores"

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

# Obtener todos los usuarios
$users = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users" -Method Get -Headers $headers

Write-Host "Usuarios en el realm:" -ForegroundColor Cyan
foreach ($user in $users) {
    Write-Host "- $($user.username): enabled=$($user.enabled), emailVerified=$($user.emailVerified), requiredActions=$($user.requiredActions -join ',')" -ForegroundColor Yellow
    
    # Actualizar usuario para limpiar required actions
    $updatePayload = @{
        enabled = $true
        emailVerified = $true
        requiredActions = @()
    } | ConvertTo-Json -Compress
    
    Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users/$($user.id)" `
        -Method Put -Body $updatePayload -Headers $headers -ContentType "application/json" | Out-Null
    
    Write-Host "  Usuario actualizado" -ForegroundColor Green
}
