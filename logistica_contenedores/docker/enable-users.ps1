# Script completo para habilitar y configurar usuarios
$KEYCLOAK_URL = "http://localhost:9090"

$adminToken = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" `
    -Method Post `
    -Body @{grant_type = "password"; client_id = "admin-cli"; username = "admin"; password = "admin"} `
    -ContentType "application/x-www-form-urlencoded").access_token

Write-Host "Habilitando y configurando usuarios..." -ForegroundColor Yellow

$users = @("operador1", "transportista1", "cliente1")

foreach ($username in $users) {
    $userList = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users?username=$username" `
        -Headers @{Authorization = "Bearer $adminToken"}
    
    if ($userList.Count -gt 0) {
        $userId = $userList[0].id
        
        # Actualizar usuario (habilitar, email verificado, etc.)
        $userUpdate = @{
            enabled = $true
            emailVerified = $true
        } | ConvertTo-Json
        
        Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/contenedores/users/$userId" `
            -Method Put `
            -Headers @{Authorization = "Bearer $adminToken"; "Content-Type" = "application/json"} `
            -Body $userUpdate | Out-Null
        
        Write-Host "[OK] Usuario '$username' habilitado" -ForegroundColor Green
    }
}

Write-Host "`nProbando login..." -ForegroundColor Yellow
try {
    $testToken = Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/contenedores/protocol/openid-connect/token" `
        -Method Post `
        -Body @{grant_type = "password"; client_id = "logistica-app"; username = "operador1"; password = "12345"} `
        -ContentType "application/x-www-form-urlencoded"
    
    Write-Host "[OK] Login exitoso!" -ForegroundColor Green
    Write-Host "Token: $($testToken.access_token.Substring(0,50))..." -ForegroundColor Gray
    
    # Guardar token globalmente
    $global:TOKEN = $testToken.access_token
} catch {
    Write-Host "[ERROR] $($_.Exception.Message)" -ForegroundColor Red
}
