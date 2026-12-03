# Guía de conexión y pruebas manuales

## Requisitos y base local

Necesitas Java 17, MySQL 8 y PowerShell en Windows. phpMyAdmin o MySQL Workbench sirven para ejecutar el SQL. La aplicación escucha en `http://localhost:8081` y usa por defecto `miparqueo_db` en `localhost:3306`; revisa `src/main/resources/application.properties`.

1. Inicia el servicio MySQL local y confirma que acepta conexiones en el puerto `3306`.
2. Abre `database/miparqueo_operaciones.sql` en MySQL Workbench o phpMyAdmin y ejecútalo. Crea `miparqueo_db`, las diez tablas, el parqueadero inicial y el espacio `A-01`. Puede volver a ejecutarse sin duplicar ese espacio. Al iniciar, la aplicación crea la cuenta administradora si falta y completa 24 espacios.
3. Usa `admin@miparqueo.local` / `admin` para iniciar sesión como administrador. Registra cuentas cliente desde el formulario de registro o `POST /api/auth/register`.
4. El backend usa `spring.jpa.hibernate.ddl-auto=validate`: valida las tablas y columnas al iniciar, no las crea ni las corrige. No ejecutes el script sobre una base existente con datos valiosos sin respaldo.

La configuración incluida usa `root` sin contraseña para instalaciones locales tipo XAMPP. Si tu MySQL tiene otra configuración, define las variables en la misma ventana PowerShell donde ejecutarás Maven:

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://localhost:3306/miparqueo_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:SPRING_DATASOURCE_USERNAME = 'tu_usuario_local'
$env:SPRING_DATASOURCE_PASSWORD = 'tu_clave_local'
```

No pongas contraseñas reales en archivos versionados ni en capturas. Quita las variables al terminar con `Remove-Item Env:SPRING_DATASOURCE_PASSWORD`.

## Limpiar, probar e iniciar

Desde la raíz del proyecto, en PowerShell:

```powershell
.\mvnw.cmd clean
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Mantén la aplicación corriendo en esa ventana para realizar las pruebas. Al iniciar, el `CommandLineRunner` crea si falta la cuenta administradora y un parqueadero activo; también completa la capacidad del parqueadero activo hasta un mínimo de 24 espacios sin modificar los ya registrados. Credencial local del administrador: `admin@miparqueo.local` / `admin`. Cámbiala para cualquier entorno compartido.

## Pruebas de API REST

Abre otra ventana PowerShell:

```powershell
$base = 'http://localhost:8081'
$nuevo = @{
  usuario = 'prueba.manual@example.com'
  contrasena = 'Temporal-123!'
  nombres = 'Prueba'
  apellidos = 'Manual'
  telefono = '0000000000'
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri "$base/api/auth/register" -ContentType 'application/json' -Body $nuevo
```

Debe responder `201 Created` con un mensaje de registro. Para el segundo inicio, usa la misma cuenta; las contraseñas se almacenan como BCrypt:

```powershell
$sesionCliente = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$loginCliente = @{ usuario = 'prueba.manual@example.com'; contrasena = 'Temporal-123!' } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "$base/api/auth/login" -ContentType 'application/json' -Body $loginCliente -WebSession $sesionCliente
```

La respuesta debe indicar autenticación satisfactoria. Un correo repetido al registrarse devuelve `409 Conflict`; credenciales incorrectas al iniciar sesión devuelven `401 Unauthorized`.

El listado REST `GET /api/usuarios` está restringido al administrador y requiere la cookie de sesión que establece el login:

```powershell
$sesionAdmin = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$loginAdmin = @{ usuario = 'admin@miparqueo.local'; contrasena = 'admin' } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "$base/api/auth/login" -ContentType 'application/json' -Body $loginAdmin -WebSession $sesionAdmin
Invoke-RestMethod -Method Get -Uri "$base/api/usuarios" -WebSession $sesionAdmin
```

Debe devolver una lista JSON; `contrasena_hash` y la contraseña en texto plano se excluyen de la serialización. Rutas REST confirmadas en el código: `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/usuarios`, `GET /api/usuarios/{id}`, `POST /api/usuarios`, `PUT /api/usuarios/{id}` y `DELETE /api/usuarios/{id}`. `DELETE` elimina permanentemente la cuenta y sus registros relacionados si no tiene un vehículo con ingreso activo; en ese caso devuelve `409 Conflict`. La cuenta administradora protegida devuelve `403 Forbidden`.

## Flujo funcional de vehículo y movimiento

Este flujo usa endpoints de formulario existentes, no endpoints REST de vehículos. Registra un vehículo en la sesión cliente y luego simula ingreso y salida desde el panel administrativo. Usa una placa nueva si ya existe `MAN123`.

```powershell
# Registra una cuenta cliente para el flujo de prueba.
$correoClienteDemo = "cliente.$([guid]::NewGuid().ToString('N'))@example.com"
$registroClienteDemo = @{
  usuario = $correoClienteDemo
  contrasena = 'Temporal-123!'
  nombres = 'Cliente'
  apellidos = 'Prueba'
  telefono = '0000000000'
} | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "$base/api/auth/register" -ContentType 'application/json' -Body $registroClienteDemo

# Inicia sesión con la cuenta cliente recién registrada.
$sesionClienteDemo = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$loginDemo = @{ usuario = $correoClienteDemo; contrasena = 'Temporal-123!' } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "$base/api/auth/login" -ContentType 'application/json' -Body $loginDemo -WebSession $sesionClienteDemo

# Registra un vehículo; el endpoint espera formulario URL-encoded.
Invoke-WebRequest -Method Post -Uri "$base/view/cliente/vehiculos" -WebSession $sesionClienteDemo -Body @{
  placa = 'MAN123'; tipo = 'automovil'; marca = 'Toyota'; modelo = 'Corolla'; color = 'Gris'
}

# Con la sesión administrativa, registra ingreso y luego salida.
Invoke-WebRequest -Method Post -Uri "$base/movimientos/ingreso" -WebSession $sesionAdmin -Body @{
  placa = 'MAN123'; tipoVehiculo = 'automovil'; usuarioCliente = $correoClienteDemo
}
Invoke-WebRequest -Method Post -Uri "$base/movimientos/salida" -WebSession $sesionAdmin -Body @{
  placa = 'MAN123'; metodo = 'Efectivo'
}
```

Verifica el mensaje en `http://localhost:8081/movimientos`, el vehículo en `http://localhost:8081/ubicacion-vehiculos` y el pago generado en `http://localhost:8081/pagos`, con sesión administrativa. El flujo de salida crea un pago pendiente; el endpoint administrativo `POST /pagos/{id}/marcar` permite marcarlo pagado desde el formulario de la aplicación.

## Verificación SQL

En phpMyAdmin/Workbench, selecciona `miparqueo_db` y ejecuta los `SELECT` incluidos en el script. Para comprobar también datos reales creados por la app, consulta `usuarios`, `parqueaderos` y `espacios` después del primer inicio. La cuenta administradora se crea al arrancar; las cuentas cliente se registran desde la aplicación.

## Problemas habituales

- `Communications link failure` / conexión rechazada: inicia MySQL y confirma host y puerto.
- `Unknown database 'miparqueo_db'`: ejecuta el script SQL y verifica el nombre de esquema.
- `Access denied for user`: configura usuario/contraseña con variables de entorno; no cambies el archivo versionado para guardar una clave local.
- `Schema-validation: missing table/column`: vuelve a ejecutar el SQL en una base vacía y compara `SHOW TABLES` y `DESCRIBE nombre_tabla` con el script. `validate` no genera tablas.
- Falla de pruebas al cargar el contexto: las pruebas de integración usan la base configurada; comprueba primero MySQL, esquema y tablas. Luego repite `.\mvnw.cmd test`.
- `409 Conflict` o placa ya registrada: usa otro correo o placa de prueba; no borres datos de otras pruebas.