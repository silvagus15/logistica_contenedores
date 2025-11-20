# Script para probar obtención de token desde Keycloak

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Test de Autenticación Keycloak" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# IMPORTANTE: Reemplazar CLIENT_SECRET con el valor real de Keycloak
$CLIENT_SECRET = "qq6kuPa1QxPTpyawrk2JXtxsF8vDqt9x"

if ($CLIENT_SECRET -eq "REEMPLAZAR_CON_CLIENT_SECRET_REAL") {
    Write-Host "ERROR: Debes editar este script y poner el Client Secret real" -ForegroundColor Red
    Write-Host "Pasos:" -ForegroundColor Yellow
    Write-Host "1. Ir a http://localhost:9090/admin" -ForegroundColor White
    Write-Host "2. Navegar a: Clients -> microservices-client -> Credentials" -ForegroundColor White
    Write-Host "3. Copiar el 'Client secret'" -ForegroundColor White
    Write-Host "4. Editar este script y reemplazar CLIENT_SECRET" -ForegroundColor White
    exit 1
}

Write-Host "Intentando obtener token para usuario: operador1" -ForegroundColor Yellow
Write-Host ""

$body = @{
    username = "operador1"
    password = "operador123"
    grant_type = "password"
    client_id = "microservices-client"
    client_secret = $CLIENT_SECRET
}

try {
    $response = Invoke-RestMethod -Uri "http://localhost:9090/realms/contenedores/protocol/openid-connect/token" `
        -Method Post -Body $body -ContentType "application/x-www-form-urlencoded" -ErrorAction Stop
    
    Write-Host "========================================" -ForegroundColor Green
    Write-Host " TOKEN OBTENIDO EXITOSAMENTE!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "Access Token (primeros 100 caracteres):" -ForegroundColor Cyan
    Write-Host $response.access_token.Substring(0, 100) -ForegroundColor White
    Write-Host "..." -ForegroundColor White
    Write-Host ""
    Write-Host "Token Type: $($response.token_type)" -ForegroundColor Cyan
    Write-Host "Expires In: $($response.expires_in) segundos" -ForegroundColor Cyan
    Write-Host ""
    
    # Decodificar y mostrar roles
    $tokenParts = $response.access_token.Split('.')
    $payload = $tokenParts[1]
    
    # Agregar padding si es necesario
    while ($payload.Length % 4 -ne 0) {
        $payload += "="
    }
    
    $decodedBytes = [System.Convert]::FromBase64String($payload)
    $decodedText = [System.Text.Encoding]::UTF8.GetString($decodedBytes)
    $tokenData = $decodedText | ConvertFrom-Json
    
    Write-Host "Roles del usuario:" -ForegroundColor Cyan
    if ($tokenData.realm_access -and $tokenData.realm_access.roles) {
        $tokenData.realm_access.roles | ForEach-Object {
            Write-Host "  - $_" -ForegroundColor White
        }
    } else {
        Write-Host "  (No se encontraron roles en el token)" -ForegroundColor Yellow
    }
    
    Write-Host ""
    Write-Host "Guardando token en variable global..." -ForegroundColor Yellow
    $global:keycloakToken = $response.access_token
    Write-Host "Token disponible en: `$global:keycloakToken" -ForegroundColor Green
    Write-Host ""
    
} catch {
    Write-Host "========================================" -ForegroundColor Red
    Write-Host " ERROR AL OBTENER TOKEN" -ForegroundColor Red
    Write-Host "========================================" -ForegroundColor Red
    Write-Host ""
    
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Write-Host "Status Code: $statusCode" -ForegroundColor Red
        
        try {
            $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
            $errorBody = $reader.ReadToEnd()
            $reader.Close()
            
            Write-Host "Respuesta del servidor:" -ForegroundColor Yellow
            Write-Host $errorBody -ForegroundColor White
            
            $errorJson = $errorBody | ConvertFrom-Json
            Write-Host ""
            Write-Host "Error: $($errorJson.error)" -ForegroundColor Red
            Write-Host "Descripción: $($errorJson.error_description)" -ForegroundColor Red
            
        } catch {
            Write-Host "No se pudo leer el cuerpo de la respuesta" -ForegroundColor Yellow
        }
    } else {
        Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    }
    
    Write-Host ""
    Write-Host "Posibles causas:" -ForegroundColor Yellow
    Write-Host "1. Client Secret incorrecto" -ForegroundColor White
    Write-Host "2. Usuario no existe o tiene acciones requeridas pendientes" -ForegroundColor White
    Write-Host "3. Realm 'contenedores' no existe" -ForegroundColor White
    Write-Host "4. Cliente 'microservices-client' no configurado correctamente" -ForegroundColor White
    Write-Host ""
    
    exit 1
}
