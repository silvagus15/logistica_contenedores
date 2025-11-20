# Script para verificar y crear usuarios en Keycloak si no existen

$KEYCLOAK_URL = "http://localhost:9090"
$REALM_NAME = "contenedores"

Write-Host "Verificando usuarios en Keycloak..." -ForegroundColor Cyan
Write-Host ""

# Obtener token de admin
$adminBody = @{
    username = "admin"
    password = "admin"
    grant_type = "password"
    client_id = "admin-cli"
}

try {
    $token = (Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" `
        -Method Post -Body $adminBody -ContentType "application/x-www-form-urlencoded").access_token
} catch {
    Write-Host "ERROR: No se pudo conectar a Keycloak" -ForegroundColor Red
    Write-Host "Asegúrate de que Keycloak esté corriendo en http://localhost:9090" -ForegroundColor Yellow
    exit 1
}

$headers = @{
    Authorization = "Bearer $token"
    "Content-Type" = "application/json"
}

# Verificar si el realm existe
try {
    $realm = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME" -Method Get -Headers $headers
    Write-Host "[OK] Realm '$REALM_NAME' existe" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Realm '$REALM_NAME' NO existe" -ForegroundColor Red
    Write-Host "Debes crear el realm primero siguiendo la guía KEYCLOAK_MANUAL_SETUP.md" -ForegroundColor Yellow
    exit 1
}

# Verificar usuarios
$expectedUsers = @("operador1", "cliente1", "transportista1")
$missingUsers = @()

foreach ($username in $expectedUsers) {
    try {
        $users = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users?username=$username&exact=true" `
            -Method Get -Headers $headers
        
        if ($users.Count -gt 0) {
            Write-Host "[OK] Usuario '$username' existe" -ForegroundColor Green
            
            # Verificar si tiene required actions
            if ($users[0].requiredActions -and $users[0].requiredActions.Count -gt 0) {
                Write-Host "     [WARN] Usuario tiene acciones requeridas: $($users[0].requiredActions -join ', ')" -ForegroundColor Yellow
                Write-Host "     Limpiando acciones requeridas..." -ForegroundColor Yellow
                
                $updatePayload = @{
                    requiredActions = @()
                } | ConvertTo-Json
                
                Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM_NAME/users/$($users[0].id)" `
                    -Method Put -Body $updatePayload -Headers $headers -ContentType "application/json" | Out-Null
                
                Write-Host "     [OK] Acciones requeridas eliminadas" -ForegroundColor Green
            }
        } else {
            Write-Host "[MISSING] Usuario '$username' NO existe" -ForegroundColor Red
            $missingUsers += $username
        }
    } catch {
        Write-Host "[ERROR] Error verificando usuario '$username'" -ForegroundColor Red
        $missingUsers += $username
    }
}

Write-Host ""

if ($missingUsers.Count -gt 0) {
    Write-Host "Faltan $($missingUsers.Count) usuario(s) por crear:" -ForegroundColor Yellow
    $missingUsers | ForEach-Object { Write-Host "  - $_" -ForegroundColor White }
    Write-Host ""
    Write-Host "Sigue los pasos en KEYCLOAK_MANUAL_SETUP.md para crear los usuarios faltantes" -ForegroundColor Yellow
} else {
    Write-Host "Todos los usuarios están creados correctamente!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Ahora puedes ejecutar: .\test-keycloak-token.ps1" -ForegroundColor Cyan
}
