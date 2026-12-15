# Decisiones técnicas: propiedades, reservas, pagos y lista de deseos

Fecha: 15/12/2026. Actualización documental para la issue #58, pendiente de revisión del equipo.

Referencia del código: `5e25769387007fdf33d1464292b65901697da67d` de `main`.

Este documento recoge decisiones que se observan en la implementación integrada. Las justificaciones explican el diseño actual y no pretenden reconstruir deliberaciones del equipo que no estén registradas.

## 1. Publicación y consulta de propiedades (#5 y #14)

- Se utiliza la entidad `Propiedad`, relacionada mediante `ManyToOne` con `Usuario`, que representa al propietario. No se crea una tabla independiente de propietarios, porque el rol ya forma parte de `Usuario`.
- `PropiedadService` valida que el usuario de la sesión existe y tiene rol `PROPIETARIO`. El título y la ubicación admiten hasta 100 caracteres y la descripción hasta 1000.
- El precio por noche se guarda con `BigDecimal`, precisión 10 y escala 2, para trabajar con importes decimales. Se admite coma o punto en la entrada y el precio debe ser positivo.
- Los tipos admitidos son `VIVIENDA` y `HABITACION`; las modalidades, `INMEDIATA` y `CONFIRMACION`.
- La consulta del catálogo y la ficha es pública. La publicación exige autenticación y rol de propietario.

Se mantiene la separación entre controlador, servicio y repositorio JPA, evitando colocar las reglas de negocio en la vista.

## 2. Búsqueda y disponibilidad (#4, #59 y #60)

La búsqueda permite combinar destino, tipo y fechas. El repositorio consulta por ubicación sin distinguir mayúsculas y, si se indica un tipo, añade ese filtro. El servicio reutiliza las reglas de fechas y disponibilidad de `ReservaService` para evitar que búsqueda y reserva apliquen criterios distintos.

Las fechas de entrada y salida se tratan como un intervalo que incluye la entrada y excluye la salida. Existe solapamiento si la entrada de una reserva existente es anterior a la salida solicitada y su salida es posterior a la entrada solicitada. Se excluyen del bloqueo las reservas rechazadas. Así se permite reservar el mismo día en el que termina otra estancia.

La búsqueda filtra por disponibilidad después de consultar las propiedades. No existen calendarios de disponibilidad independientes ni un sistema de búsqueda geográfica avanzada.

## 3. Persistencia y creación de reservas (#59 y #60)

La entidad `Reserva` relaciona al inquilino con una propiedad y conserva las fechas, el total y el estado. Las fechas se representan con `LocalDate` y el importe con `BigDecimal` (precisión 19, escala 2). El total se calcula en el servidor multiplicando el precio por noche por el número de noches, sin confiar en un importe enviado por el navegador.

`ReservaService` verifica el rol de inquilino en la base de datos, la existencia del alojamiento, las fechas y la ausencia de solapamientos. No se admiten fechas de entrada pasadas ni una salida igual o anterior a la entrada. La modalidad del alojamiento determina el estado inicial: `CONFIRMADA` para reserva inmediata y `PENDIENTE` para reserva con confirmación.

El método de creación está sincronizado con `synchronized` para serializar las operaciones de reserva de la misma instancia del servicio. Esta solución es adecuada para el entorno de laboratorio de una instancia, pero no garantiza exclusión entre varios procesos o servidores; para ese escenario haría falta una estrategia de concurrencia en la base de datos.

## 4. Gestión y consulta de reservas (#61 y #62)

El propietario consulta únicamente las solicitudes pendientes de sus propios alojamientos desde `/reservas/solicitudes`. Antes de confirmar o rechazar se comprueba que la solicitud existe, pertenece a una propiedad suya y continúa pendiente.

Una solicitud pendiente puede pasar a confirmada o rechazada. Una solicitud ya resuelta no se vuelve a responder. Una reserva rechazada deja libres sus fechas.

El inquilino consulta exclusivamente sus propias reservas desde `/reservas`, ordenadas por fecha de entrada descendente. Se muestran alojamiento, fechas, total y estado. El estado se diferencia mediante texto y color, no únicamente mediante color.

## 5. Pago simulado (#63)

Cada reserva tiene un `Pago` obligatorio mediante una relación `OneToOne` con persistencia en cascada. Se guarda el método de pago (`TARJETA_CREDITO`, `TARJETA_DEBITO` o `PAYPAL`), una referencia UUID única y un indicador `devuelto`.

No se solicitan ni almacenan datos de tarjetas y no se integra una pasarela bancaria. Al rechazar una solicitud, el servicio marca el pago como devuelto. Tanto el cobro como la devolución son simulados.

## 6. Lista de deseos (#64)

La entidad `Deseo` relaciona un inquilino con una propiedad. Se comprueba el rol y se evita duplicar el par inquilino-propiedad mediante una consulta previa y la restricción única `uk_deseo` en la base de datos.

La lista personal se consulta desde `/deseos`. Guardar o quitar un alojamiento no crea una reserva ni altera su disponibilidad. La lista se obtiene utilizando el identificador de usuario de la sesión.

## 7. Limitaciones y alcance

- H2 funciona en memoria para el laboratorio: los datos se pierden al detener la aplicación.
- El pago y la devolución no realizan operaciones bancarias reales.
- La disponibilidad se calcula a partir de las reservas, no de un calendario de apertura del propietario.
- La sincronización de reservas no sustituye un mecanismo de concurrencia distribuido.
- La revisión final de pruebas y métricas se recoge en el Plan de Pruebas y el Plan de Calidad.

## Documentación relacionada

- [Modelo actualizado de entidades](../diagrams/modelo-entidades.md).
- [Decisión del registro de usuarios](registro-usuarios.md).
- [Decisión del registro de propietarios](registro-propietarios.md).
- [Decisión del inicio de sesión](inicio-sesion.md).
- [Plan de Pruebas](../testing/TEST_PLAN.md).
- [Plan de Calidad](../quality/QUALITY_PLAN.md).
