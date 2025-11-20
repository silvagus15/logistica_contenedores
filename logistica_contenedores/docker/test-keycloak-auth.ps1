# Script para probar autenticación Keycloak con la nueva configuración
# Basado en prácticas de proyectos anteriores

$ErrorActionPreference = "Continue"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   TEST KEYCLOAK - CONFIGURACIÓN SIMPLE" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

$keycloakUrl = "http://localhost:9090"
$realm = "contenedores"
$clientId = "logistica-app"

# Usuarios de prueba
$usuarios = @(
    @{username = "operador"; password = "operador123"; rol = "OPERADOR"},
    @{username = "cliente"; password = "cliente123"; rol = "CLIENTE"},
    @{username = "transportista"; password = "transportista123"; rol = "TRANSPORTISTA"}
)

Write-Host "Esperando a que Keycloak esté listo..." -ForegroundColor Yellow
Start-Sleep -Seconds 5

foreach ($usuario in $usuarios) {
    Write-Host "`n--- Probando usuario: $($usuario.username) ---" -ForegroundColor Green
    
    try {
        # Obtener token
        $tokenUrl = "$keycloakUrl/realms/$realm/protocol/openid-connect/token"
        
        $body = @{
            grant_type = "password"
            client_id = $clientId
            username = $usuario.username
            password = $usuario.password
            scope = "openid profile email"
        }
        
        Write-Host "Solicitando token..." -ForegroundColor Gray
        $response = Invoke-RestMethod -Uri $tokenUrl -Method Post -Body $body -ContentType "application/x-www-form-urlencoded"
        
        if ($response.access_token) {
            Write-Host "✅ Token obtenido exitosamente!" -ForegroundColor Green
            
            # Decodificar JWT payload (parte media del token)
            $tokenParts = $response.access_token -split '\.'
            if ($tokenParts.Length -eq 3) {
                $payload = $tokenParts[1]
                # Agregar padding si es necesario
                while ($payload.Length % 4 -ne 0) {
                    $payload += "="
                }
                $payloadBytes = [Convert]::FromBase64String($payload)
                $payloadJson = [System.Text.Encoding]::UTF8.GetString($payloadBytes)
                $tokenData = $payloadJson | ConvertFrom-Json
                
                Write-Host "   Usuario: $($tokenData.preferred_username)" -ForegroundColor Cyan
                Write-Host "   Email: $($tokenData.email)" -ForegroundColor Cyan
                
                if ($tokenData.realm_access.roles) {
                    Write-Host "   Roles: $($tokenData.realm_access.roles -join ', ')" -ForegroundColor Cyan
                }
                
                Write-Host "   Expira en: $($response.expires_in) segundos" -ForegroundColor Cyan
            }
            
            # Probar endpoint protegido
            Write-Host "`n   Probando acceso a endpoint protegido..." -ForegroundColor Yellow
            
            try {
                $headers = @{
                    "Authorization" = "Bearer $($response.access_token)"
                }
                
                $testUrl = "http://localhost:8084/logistica/geo/test-buenos-aires"
                $testResponse = Invoke-RestMethod -Uri $testUrl -Method Get -Headers $headers
                
                Write-Host "   ✅ Acceso autorizado al endpoint!" -ForegroundColor Green
                Write-Host "   Distancia: $($testResponse.distanciaKm) km" -ForegroundColor Gray
                
            } catch {
                Write-Host "   ⚠️  Endpoint aún sin OAuth2 (esperado en testing): $($_.Exception.Message)" -ForegroundColor Yellow
            }
            
        } else {
            Write-Host "❌ No se pudo obtener token" -ForegroundColor Red
        }
        
    } catch {
        Write-Host "❌ Error al autenticar:" -ForegroundColor Red
        Write-Host "   $($_.Exception.Message)" -ForegroundColor Red
        
        if ($_.Exception.Response) {
            $stream = $_.Exception.Response.GetResponseStream()
            $reader = New-Object System.IO.StreamReader($stream)
            $errorBody = $reader.ReadToEnd()
            Write-Host "   Detalles: $errorBody" -ForegroundColor Red
        }
    }
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "   FIN DE PRUEBAS" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan
