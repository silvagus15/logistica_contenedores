# Guía de Configuración Manual de Keycloak

## Acceso a Keycloak
1. Abrir navegador en: http://localhost:9090/admin
2. Usuario: admin
3. Contraseña: admin

## Paso 1: Crear Realm
1. Click en "master" (esquina superior izquierda)
2. Click en "Create Realm"
3. Nombre: contenedores
4. Click "Create"

## Paso 2: Crear Roles
1. En el menú lateral, click "Realm roles"
2. Click "Create role"
3. Crear estos 3 roles:
   - CLIENTE
   - OPERADOR
   - TRANSPORTISTA

## Paso 3: Crear Cliente OAuth2
1. En el menú lateral, click "Clients"
2. Click "Create client"
3. Client ID: microservices-client
4. Client authentication: ON
5. Authentication flow:
   - Standard flow: ON
   - Direct access grants: ON
6. Valid redirect URIs: *
7. Web origins: *
8. Click "Save"
9. Ir a pestaña "Credentials"
10. Copiar el "Client secret" (necesario para los microservicios)

## Paso 4: Crear Usuarios

**IMPORTANTE**: Crear usuarios paso a paso cuidadosamente:

### Usuario 1: operador1
1. Click "Users" en el menú lateral
2. Click "Create new user"
3. Llenar el formulario:
   - Username: `operador1`
   - Email: `operador1@test.com`
   - Email verified: **Marcar ON** (importante)
   - First name: `Operador`
   - Last name: `Uno`
4. Click "Create"
5. Ir a pestaña **"Credentials"**:
   - Click "Set password"
   - Password: `operador123`
   - Password confirmation: `operador123`
   - Temporary: **Desmarcar OFF** (importante)
   - Click "Save"
   - Confirmar en el diálogo
6. Ir a pestaña **"Role mappings"**:
   - Click "Assign role"
   - Filtrar por "Filter by realm roles"
   - Seleccionar `OPERADOR`
   - Click "Assign"

### Usuario 2: cliente1
Repetir los mismos pasos con:
- Username: `cliente1`
- Email: `cliente1@test.com`
- Password: `cliente123`
- Rol: `CLIENTE`

### Usuario 3: transportista1
Repetir los mismos pasos con:
- Username: `transportista1`
- Email: `transportista1@test.com`
- Password: `transportista123`
- Rol: `TRANSPORTISTA`

## Paso 5: Probar Configuración

1. Editar el archivo `test-keycloak-token.ps1`
2. Reemplazar `REEMPLAZAR_CON_CLIENT_SECRET_REAL` con el Client Secret que copiaste en el Paso 3
3. Ejecutar el script:

```powershell
# Abrir la carpeta `docker` del proyecto
# Desde la raíz del repositorio ejecutar:
cd ./logistica_contenedores/docker

# Nota: este documento antes usaba una ruta absoluta del equipo del autor.
# Usar rutas relativas para que las instrucciones funcionen en cualquier equipo.
.\test-keycloak-token.ps1
```

Si ves el mensaje "TOKEN OBTENIDO EXITOSAMENTE!", la configuración está correcta.

## Solución de Problemas

Si obtienes error "unauthorized_client" o "Invalid client credentials":
- Verifica que el Client Secret esté correcto
- En Keycloak, ve a Clients -> microservices-client -> Settings
- Asegúrate que "Client authentication" esté ON
- Asegúrate que "Direct access grants" esté habilitado

Si obtienes error "Account is not fully set up":
- Ve a Users -> selecciona el usuario
- En pestaña Details, verifica que "Email verified" esté ON
- En pestaña Details, asegúrate que "Required user actions" esté vacío
- Si hay acciones pendientes, elimínalas y guarda

## Actualizar application.yaml
Una vez que el script funcione, el Client Secret ya está validado y puede usarse en los microservicios.
