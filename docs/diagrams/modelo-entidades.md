# Modelo de entidades implementado

Actualización del 15/12/2026 — issue #58.
Código de referencia en `main`: `5e25769387007fdf33d1464292b65901697da67d`.
Este documento describe el modelo implementado, no el diseño futuro completo. Complementa el [modelo histórico del registro](registro-usuarios.md).

## Diagrama de clases

```mermaid
classDiagram
    class Usuario {
        Long id
        String email
        String nombre
        String apellidos
        String tipoDocumento
        String paisEmisor
        String numeroDocumento
        String rol
        String contrasena
    }
    class Propiedad {
        Long id
        String titulo
        String ubicacion
        String descripcion
        BigDecimal precio
        String tipo
        String modalidad
    }
    class Reserva {
        Long id
        LocalDate fechaEntrada
        LocalDate fechaSalida
        BigDecimal total
        String estado
        getNoches() long
        getDiasQueFaltan() long
    }
    class Pago {
        Long id
        String metodo
        String referencia
        boolean devuelto
    }
    class Deseo {
        Long id
    }
    Usuario "1" -- "0..*" Propiedad : propietario
    Usuario "1" -- "0..*" Reserva : inquilino
    Propiedad "1" -- "0..*" Reserva : alojamiento
    Reserva "0..1" -- "1" Pago : pago
    Usuario "1" -- "0..*" Deseo : inquilino
    Propiedad "1" -- "0..*" Deseo : alojamiento guardado
```

## Entidades y restricciones

Todas las entidades tienen un identificador `Long` generado mediante `GenerationType.IDENTITY`.

| Entidad | Tabla | Datos y restricciones principales |
| --- | --- | --- |
| Usuario | `usuarios` | Email único; documento único por tipo, país emisor y número; rol `INQUILINO` o `PROPIETARIO`; hash BCrypt de la contraseña. |
| Propiedad | `propiedades` | Propietario obligatorio; título y ubicación de hasta 100 caracteres, descripción de hasta 1000; precio `BigDecimal` con precisión 10 y escala 2; tipo y modalidad obligatorios. |
| Reserva | `reservas` | Inquilino, propiedad, fechas, total, estado y pago obligatorios; total con precisión 19 y escala 2; estados `PENDIENTE`, `CONFIRMADA` o `RECHAZADA`. |
| Pago | `pagos` | Método de pago, referencia UUID única y marca de devolución. No contiene datos bancarios. |
| Deseo | `deseos` | Inquilino y propiedad obligatorios; restricción única sobre la pareja `inquilino_id`, `propiedad_id`. |

## Relaciones JPA

- Una propiedad pertenece a un usuario propietario (`propietario_id`, `ManyToOne`).
- Una reserva pertenece a un inquilino y a una propiedad (`inquilino_id` y `propiedad_id`, `ManyToOne`).
- Cada reserva tiene un pago obligatorio (`pago_id`, `OneToOne`, único, con `CascadeType.ALL`). Un pago no puede estar asociado a más de una reserva. El flujo de reserva crea ambos conjuntamente.
- Cada deseo vincula un inquilino y una propiedad. La restricción única evita duplicados para el mismo inquilino.
- Los roles se representan mediante un atributo de Usuario, no mediante entidades o tablas separadas. Los permisos se comprueban en los servicios.

## Flujo de realización de reservas

```mermaid
flowchart TD
    A[Inquilino autenticado] --> B[Detalle de propiedad]
    B --> C[Seleccionar fechas y método de pago]
    C --> D[ReservaController]
    D --> E[ReservaService]
    E --> F{Permisos, fechas, disponibilidad y método válidos}
    F -->|No| G[Rechazar operación]
    F -->|Sí| H[Calcular noches e importe]
    H --> I{Modalidad inmediata}
    I -->|Sí| J[CONFIRMADA]
    I -->|No| K[PENDIENTE]
    J --> L[Guardar reserva y pago simulado]
    K --> L
    L --> M[(H2)]
```

## Estados de la reserva

```mermaid
stateDiagram-v2
    [*] --> CONFIRMADA : reserva inmediata
    [*] --> PENDIENTE : requiere confirmación
    PENDIENTE --> CONFIRMADA : propietario confirma
    PENDIENTE --> RECHAZADA : propietario rechaza
```

Solo el propietario del alojamiento puede resolver una solicitud pendiente. Una reserva ya resuelta no vuelve a cambiar de estado mediante este flujo. Al rechazar se marca el pago como devuelto.

Las reservas pendientes y confirmadas ocupan fechas; las rechazadas no. Se considera solapamiento si la entrada de una reserva existente es anterior a la salida solicitada y su salida es posterior a la entrada solicitada. Se permite entrar el mismo día que sale otro inquilino.

## Alcance y limitaciones

- H2 está configurada en memoria para el laboratorio: los datos se pierden al detener la aplicación.
- Los pagos y devoluciones son simulados.
- Las noches y los días restantes se calculan a partir de las fechas, no son columnas adicionales.
- La disponibilidad se deriva de las reservas, no de un calendario propio de cada alojamiento.
- Este diagrama refleja las entidades JPA y los flujos inspeccionados; no añade funcionalidades ni representa todas las clases de controladores, servicios y repositorios.

Issues relacionadas: #5, #14, #4, #59, #60, #61, #62, #63 y #64.
