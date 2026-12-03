# Modelo entidad-relación MiParqueo

El diagrama se deriva de las diez entidades JPA (`@Entity`) y de los nombres declarados en `@Table`, `@Column` y `@JoinColumn`. Las etiquetas `PK`, `FK` y `UK` identifican clave primaria, clave foránea y columna con restricción única. Las relaciones muestran la cardinalidad del esquema SQL de `database/miparqueo_operaciones.sql`.

```mermaid
erDiagram
    USUARIOS {
        INT id_usuario PK
        VARCHAR nombres
        VARCHAR apellidos
        VARCHAR correo UK
        VARCHAR telefono
        VARCHAR contrasena_hash
        TIMESTAMP fecha_registro
        VARCHAR estado
    }
    PARQUEADEROS {
        INT id_parqueadero PK
        VARCHAR nombre
        VARCHAR direccion
        VARCHAR ciudad
        DECIMAL latitud
        DECIMAL longitud
        INT total_espacios
        VARCHAR estado
    }
    ESPACIOS {
        INT id_espacio PK
        INT id_parqueadero FK
        VARCHAR codigo_espacio
        VARCHAR tipo_espacio
        VARCHAR estado
        VARCHAR nivel
        VARCHAR zona
    }
    VEHICULOS {
        INT id_vehiculo PK
        INT id_usuario FK
        VARCHAR placa UK
        VARCHAR tipo_vehiculo
        VARCHAR marca
        VARCHAR modelo
        VARCHAR color
        VARCHAR codigo_qr UK
        BOOLEAN activo
    }
    RESERVAS {
        INT id_reserva PK
        INT id_usuario FK
        INT id_vehiculo FK
        INT id_espacio FK
        VARCHAR codigo_reserva UK
        TIMESTAMP fecha_reserva
        DATETIME hora_inicio
        DATETIME hora_fin_estimada
        VARCHAR estado
    }
    INGRESOS_SALIDAS {
        INT id_movimiento PK
        INT id_reserva FK
        INT id_vehiculo FK
        DATETIME hora_ingreso
        DATETIME hora_salida
        VARCHAR metodo_acceso
        VARCHAR observaciones
    }
    PAGOS {
        INT id_pago PK
        INT id_reserva FK
        DECIMAL monto
        VARCHAR metodo_pago
        VARCHAR estado_pago
        DATETIME fecha_pago
        VARCHAR referencia_transaccion UK
    }
    FIDELIZACION {
        INT id_fidelizacion PK
        INT id_usuario FK_UK
        INT puntos_acumulados
        VARCHAR nivel
        TIMESTAMP ultima_actualizacion
    }
    NOTIFICACIONES {
        INT id_notificacion PK
        INT id_usuario FK
        VARCHAR titulo
        VARCHAR mensaje
        VARCHAR tipo
        TIMESTAMP fecha_envio
        BOOLEAN leida
    }
    UBICACIONES_VEHICULO {
        INT id_ubicacion PK
        INT id_movimiento FK
        DECIMAL latitud
        DECIMAL longitud
        VARCHAR nivel
        VARCHAR zona
        TIMESTAMP fecha_registro
    }

    USUARIOS ||--o{ VEHICULOS : registra
    USUARIOS ||--o{ RESERVAS : solicita
    USUARIOS ||--o| FIDELIZACION : acumula
    USUARIOS ||--o{ NOTIFICACIONES : recibe
    PARQUEADEROS ||--o{ ESPACIOS : contiene
    ESPACIOS ||--o{ RESERVAS : asignado_a
    VEHICULOS ||--o{ RESERVAS : utiliza
    VEHICULOS ||--o{ INGRESOS_SALIDAS : genera
    RESERVAS o|--o{ INGRESOS_SALIDAS : asociada
    RESERVAS ||--o{ PAGOS : genera
    INGRESOS_SALIDAS ||--o{ UBICACIONES_VEHICULO : registra
```

## Notas de mapeo

- `Puesto` es la entidad JPA de `espacios`; conserva `parqueaderoId` como un campo escalar llamado `id_parqueadero`, sin asociación JPA. El script SQL define la clave foránea `espacios.id_parqueadero` hacia `parqueaderos.id_parqueadero`, como el esquema relacional usado por el proyecto.
- `Movimiento`, `Alerta` y `Puesto` se almacenan respectivamente en `ingresos_salidas`, `notificaciones` y `espacios`.
- `Fidelizacion.id_usuario` es una FK única y por eso cada usuario tiene cero o un registro de fidelización. `ingresos_salidas.id_reserva` admite `NULL`; los movimientos también pueden no venir de una reserva.
- Los atributos JPA marcados `@Transient` no forman parte del esquema ni del diagrama.

## Exportar el PNG

`docs/MER.mmd` es la fuente Mermaid independiente. Instala Node.js, y desde la raíz ejecuta:

```powershell
npx --yes @mermaid-js/mermaid-cli -i docs/MER.mmd -o docs/MER.png -b white
```

