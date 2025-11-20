Write-Host "Configurando usuarios con kcadm..." -ForegroundColor Yellow

docker exec keycloak-contenedores /opt/keycloak/bin/kcadm.sh config credentials --server http://localhost:9090 --realm master --user admin --password admin 2>$null

docker exec keycloak-contenedores /opt/keycloak/bin/kcadm.sh create users -r contenedores -s username=operador1 -s enabled=true -s emailVerified=true 2>$null
docker exec keycloak-contenedores /opt/keycloak/bin/kcadm.sh set-password -r contenedores --username operador1 --new-password 12345 2>$null
docker exec keycloak-contenedores /opt/keycloak/bin/kcadm.sh add-roles -r contenedores --uusername operador1 --rolename OPERADOR 2>$null
Write-Host "[OK] operador1 creado" -ForegroundColor Green

docker exec keycloak-contenedores /opt/keycloak/bin/kcadm.sh create users -r contenedores -s username=transportista1 -s enabled=true -s emailVerified=true 2>$null
docker exec keycloak-contenedores /opt/keycloak/bin/kcadm.sh set-password -r contenedores --username transportista1 --new-password 12345 2>$null
docker exec keycloak-contenedores /opt/keycloak/bin/kcadm.sh add-roles -r contenedores --uusername transportista1 --rolename TRANSPORTISTA 2>$null
Write-Host "[OK] transportista1 creado" -ForegroundColor Green

docker exec keycloak-contenedores /opt/keycloak/bin/kcadm.sh create users -r contenedores -s username=cliente1 -s enabled=true -s emailVerified=true 2>$null
docker exec keycloak-contenedores /opt/keycloak/bin/kcadm.sh set-password -r contenedores --username cliente1 --new-password 12345 2>$null
docker exec keycloak-contenedores /opt/keycloak/bin/kcadm.sh add-roles -r contenedores --uusername cliente1 --rolename CLIENTE 2>$null
Write-Host "[OK] cliente1 creado" -ForegroundColor Green

Write-Host "Probando login..." -ForegroundColor Yellow
$token = Invoke-RestMethod -Uri "http://localhost:9090/realms/contenedores/protocol/openid-connect/token" -Method Post -Body @{grant_type="password"; client_id="logistica-app"; username="operador1"; password="12345"} -ContentType "application/x-www-form-urlencoded"
Write-Host "[OK] LOGIN EXITOSO!" -ForegroundColor Green
$global:TOKEN = $token.access_token
