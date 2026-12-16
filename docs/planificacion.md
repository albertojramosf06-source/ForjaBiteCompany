# Planificación y dependencias (#34)

Este documento cierra la #34. Recoge cómo se ha organizado el trabajo por iteraciones, las dependencias entre funcionalidades, las dudas de la #15 y el siguiente incremento. El Project [ForjaByte Company-Planificacion](https://github.com/users/albertojramosf06-source/projects/2) es la fuente del estado de cada issue. Este documento explica ese estado y no lo sustituye.

Actualizado el 15/12/2026 por Alberto, a partir del Project, las issues y las PR integradas en `main`.

## Iteraciones

Las iteraciones son de dos semanas desde el 16/09/2026, como configura el Project. La 6 es la que propuso Carlos en la #34 el 26/10. La 7 se ajusta al cierre de S10 y termina el día de la entrega.

| Iteración | Fechas | Issues terminadas | Contenido |
|---|---|---|---|
| 1 | 16/09 – 29/09 | — | Encargo y alta de las historias (#4, #5) |
| 2 | 30/09 – 13/10 | #6, #13 | Estructura del proyecto y carpeta `.mvn` |
| 3 | 14/10 – 27/10 | #10, #16, #18, #20, #26 | Registro de usuarios, AI_USAGE, documentación, Plan de Configuración y Plan de Calidad |
| 4 | 28/10 – 10/11 | — | Desarrollo de #11 y #12 (planificadas aquí, terminadas después) |
| 5 | 11/11 – 24/11 | #12 | Inicio de sesión (PR #40, 14/11) |
| 6 | 25/11 – 08/12 | #11 | Registro de propietarios (PR #39, 02/12) |
| 7 | 09/12 – 16/12 | #4, #5, #14, #41, #43, #46, #59–#65 | Hitos 2 y 3, publicar y consultar alojamientos, búsqueda, reservas, pagos, lista de deseos, errores por campo y cierre |

En el Project, cada issue tiene la iteración en la que se terminó de verdad. Hay varios desfases respecto a lo planificado:

- **#11 y #12:** Carlos las planificó en la 4 y se terminaron en la 6 y en la 5.
- **#5, #14 y #4:** planificadas en las iteraciones 5 (#5 y #14) y 6 (#4); las tres se terminaron en la 7.
- **#61 y #65:** estaban en la 5 porque no existía ninguna iteración posterior. Se han movido a la 7, que es cuando se hicieron.

**Discrepancia de la Iteration 3.** El Plan de Calidad citaba «Oct 14 - Oct 26» y el Project configura 14 días desde el 14/10, es decir, hasta el 27/10. Se toma como válido el Project, que es la herramienta de seguimiento del equipo.

## Dependencias

```mermaid
flowchart LR
    I13["#13 Estructura"] --> I10["#10 Registro de usuarios"]
    I10 --> I11["#11 Registro de propietarios"]
    I11 --> I12["#12 Inicio de sesión"]
    I12 --> I5["#5 Publicar alojamiento"]
    I5 --> I14["#14 Consultar inmueble"]
    I5 --> I59["#59 Guardar reservas"]
    I59 --> I60["#60 Reservar"]
    I60 --> I61["#61 Confirmar o rechazar"]
    I60 --> I62["#62 Mis reservas"]
    I60 --> I63["#63 Pago simulado"]
    I61 --> I63
    I60 --> I4["#4 Buscar por fechas"]
    I14 --> I64["#64 Lista de deseos"]
    I10 --> I65["#65 Errores por campo"]
```

- El orden **#11 → #12 → #5 → #14 → #4** es el que propuso Carlos en la #34 y se ha respetado.
- La **#4** se hizo al final porque la disponibilidad por fechas reutiliza `ReservaService.estaLibre`, que se creó en la **#60**.
- La **#63** añadió el pago y la devolución al método de rechazo que ya existía en la **#61** (integrada antes), por eso el pago depende de la confirmación. También cambió el constructor de `Reserva`, así que las PR que crean reservas en sus pruebas (#72) tuvieron que adaptarse después de integrarla.
- Las PR de la iteración 7 que añadían texto al final de `AI_USAGE.md` y `TEST_PLAN.md` chocaron entre sí. Se resolvieron conservando las entradas de todos.

## Responsables

En el Project, el responsable de cada issue es quien la tiene asignada. En las issues cerradas sin responsable (#59, #60, #62, #63 y #64) se ha puesto el autor de la PR que las cerró.

Reparto del cierre propuesto por Jorge el 15/12, pendiente de confirmar por el grupo:

| Responsable | Tareas |
|---|---|
| Carlos | #57, pruebas débiles y su actualización en el TEST_PLAN |
| Alberto | Project, #34, planificación y dependencias |
| Diego | README, Plan de Configuración, diagramas y decisiones técnicas (#58) |
| Alex | Auditoría final, revisión de los tres hitos agénticos y AI_USAGE (#58) |
| Jorge | SonarQube, JaCoCo, Plan de Calidad, comprobación final y versión definitiva |

Cuando todo esté integrado: clonar desde cero, ejecutar `clean verify`, analizar con Sonar y crear la etiqueta o release de entrega (S10, diap. 13).

## Dudas de la #15

La #15 sigue abierta porque **no hay respuestas reales del cliente**. Se separan tres tipos de cosas: lo que aclara el enunciado, lo que el equipo ha decidido al implementar (y que habría que confirmar con el cliente) y lo que sigue abierto.

| Duda | Aclarado por el enunciado | Decisión del equipo en la implementación | Pendiente |
|---|---|---|---|
| Relación usuario, inquilino y propietario | — | Cada cuenta tiene un único rol, inquilino o propietario (#10, #11), y el email no puede repetirse | Si una persona puede tener los dos roles |
| Quién confirma | El propietario confirma o rechaza las solicitudes | Implementado en #61 | Significado exacto de «Confirmar disponibilidad» |
| Reserva inmediata y solicitud | La inmediata se completa directamente; la solicitud requiere decisión del propietario y también se paga | Modalidad del anuncio (#5) y estado de la reserva (#60, #61) | — |
| Pago real o simulado | Se paga al reservar o solicitar; si se rechaza, se devuelve | Pago **simulado** con crédito, débito o PayPal, sin datos de tarjeta (#63) | Confirmar que el simulado es suficiente |
| Datos obligatorios del registro | — | Todos los campos del formulario son obligatorios y se validan DNI y pasaporte (#10, #11, #65) | Confirmar con el cliente |
| Datos obligatorios de una propiedad | — | Título, ubicación, descripción, precio, tipo y modalidad (#5) | Fotos |
| Política de cancelación | — | No implementada | Qué incluye y quién la define |
| Lista de deseos y filtros | El enunciado los contempla | Lista de deseos (#64) y búsqueda por destino, tipo y fechas (#4) | Filtros avanzados |
| Aviso al inquilino si se rechaza | Se notifica al inquilino | El estado aparece en «Mis reservas» (#62, #63) | Notificaciones (correo u otro canal) |

## Siguiente incremento

Lo que no ha entrado en la entrega, con sus dependencias. No se ha abierto ninguna issue nueva: se hará con el equipo después de la exposición, junto con la #35.

| Funcionalidad | Depende de | Notas |
|---|---|---|
| Fotos de los alojamientos | #5 | Afecta a la entidad `Propiedad` y a la portada |
| «Mis propiedades», editar y borrar anuncios | #5 | Hay que decidir qué pasa con las reservas activas |
| Filtros avanzados (precio, capacidad...) | #4 | El cliente tiene que decir cuáles |
| Política de cancelación | #60, #63 (y respuesta de la #15) | No se puede diseñar sin la regla del cliente |
| Notificaciones al inquilino y al propietario | #61, #63 | Canal por decidir |
| Revisar la expresión regular del correo | — | Acuerdo 3 de la retrospectiva S10 (Diego y Jorge) |
| Seguimiento posterior a la exposición | Exposición | #35, con observaciones reales |

## Estado del Project

### Cierre del 16/12/2026

Tras integrar la [PR #83](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/83), el [Project](https://github.com/users/albertojramosf06-source/projects/2) contiene 29 tarjetas. Las tres tareas que se completaron desde la revisión anterior son la planificación (#34), el refuerzo de las pruebas (#57) y la actualización de la documentación (#58).

| Estado | Tarjetas | Situación al cierre |
|---|---:|---|
| Done | 27 | Incluye #34, #57 y #58. |
| In progress | 0 | No hay tareas en curso. |
| Ready | 1 | La [#15](https://github.com/albertojramosf06-source/ForjaBiteCompany/issues/15) sigue abierta a la espera de respuestas del cliente (P1, iteración 7). |
| Backlog | 1 | La [#35](https://github.com/albertojramosf06-source/ForjaBiteCompany/issues/35) se retomará después de la exposición para registrar las observaciones recibidas (P2, sin iteración asignada). |

### Revisión del 15/12/2026 (histórico)

- **In progress:** #34 (Alberto).
- **Ready:** #15, #57 y #58, todas en la iteración 7 y con prioridad P1.
- **Backlog:** #35 (P2), sin iteración hasta que haya exposición.
- **Done:** las demás, cada una en la iteración en la que se terminó.
