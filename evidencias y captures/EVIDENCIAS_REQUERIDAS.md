# Evidencias requeridas

## Credencial local de administrador

- Correo: `admin@miparqueo.local`
- Contraseña: `admin`

Es una credencial de demostración para la base local. Si la cuenta ya existía, la contraseña puede ser distinta. Cámbiala antes de usar la aplicación en un entorno compartido.

1. `01-mysql-conexion.png`: phpMyAdmin o MySQL Workbench mostrando conexión local activa, esquema `miparqueo_db` y tablas del esquema.
2. `02-tablas-esquema.png`: estructura de tablas clave con sus PK/FK visible, por ejemplo `reservas`, `vehiculos` e `ingresos_salidas`.
3. `03-backend-iniciado.png`: consola con `Started AppmiparqueoApplication` y el puerto `8081`; recorta cualquier dato de conexión sensible.
4. `04-registro-rest.png`: solicitud `POST /api/auth/register`, payload de ejemplo sin secretos reales y respuesta `201 Created`.
5. `05-login-rest.png`: `POST /api/auth/login` con respuesta de éxito. Oculta el valor de `JSESSIONID` si la herramienta muestra cookies.
6. `06-listado-usuarios.png`: respuesta de `GET /api/usuarios` autenticado como administrador; no debe aparecer `contrasena_hash`.
7. `07-flujo-vehiculo-movimiento.png`: vehículo de prueba registrado y movimiento de ingreso/salida visible en la interfaz.
8. `08-consultas-sql.png`: resultados de los `SELECT` del script para parqueadero/espacios, reservas y pagos creados durante las pruebas en la aplicación.
9. `09-pruebas-maven.png`: consola mostrando `BUILD SUCCESS` al ejecutar `.\mvnw.cmd test`, incluyendo el resumen de pruebas.
10. `10-mer.png`: diagrama entidad-relación completo visible o captura del PNG exportado.

