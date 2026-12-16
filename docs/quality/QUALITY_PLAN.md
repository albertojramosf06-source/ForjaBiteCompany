# Plan de Calidad

> El 16/12/2026 se verificó main en f4e07bb tras integrar las PR #79 y #81. Las 176 pruebas pasaron sin fallos, errores ni omisiones. [Evidencia de verificación](../auditoria-final-s10.md).

### Deuda de entrega del 16/12/2026

SonarQube registró una cobertura global del 97,8 % y un Quality Gate **Failed** por 352 incidencias nuevas, incluidas 7 bloqueantes. La versión de entrega se identifica con el nombre `v1.0.0`. El panel muestra 451 incidencias de mantenibilidad y ninguna de seguridad o fiabilidad. Conservar este diagnóstico junto con las limitaciones funcionales del README.

Las [siete bloqueantes](http://172.20.48.132:9000/project/issues?issueStatuses=OPEN%2CCONFIRMED&inNewCodePeriod=true&severities=BLOCKER&id=ForjaByte-Company) corresponden a la regla de cabeceras Java S1451. Afectan a los cinco package-info.java del paquete raíz, domain, repository, service y web, además de HomeController.java y SesionController.java. La [evidencia de d38cbe1](evidencias/sonar-s10-d38cbe1/README.md) explica que el perfil Software&Solutions deja `headerFormat` vacío y `isRegularExpression` en falso. En esta versión del analizador Java, la comparación literal exige una primera línea vacía.

Los cinco `package-info.java` empiezan con Javadoc desde su creación. La [PR #81](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/81/files) eliminó la primera línea vacía de los dos controladores, que conservan el comentario del proyecto. Esto explica el paso de cinco a siete bloqueantes. La corrección propuesta consiste en añadir esa línea a los siete archivos y conservar sus comentarios.

Capturas disponibles sin VPN del [código nuevo](evidencias/sonar-s10-f4e07bb/nuevo.jpg) y del [código global](evidencias/sonar-s10-f4e07bb/global.jpg).

Se propone mantener esta deuda visible y tratarla en una revisión posterior sin modificar licencias ni relajar el Gate. Estos avisos documentales no indican un fallo funcional. Corregir solo los siete dejaría 345 incidencias nuevas si lo demás se mantiene. Para validar una futura corrección, ejecutar clean verify y repetir el análisis con el mismo perfil.

> **16/12/2026 · S10.** Tras incorporar main (`d986519`), la copia aislada de las fuentes de `8c69ea9` superó `.\mvnw.cmd clean verify` con Java 17 y 166 pruebas sin fallos, errores ni omisiones. JaCoCo registró 506/517 líneas (97,87 %) y 179/184 ramas (97,28 %). Se compararon los 57 archivos de fuentes, recursos, POM y wrapper con los de la rama. La medición final de Sonar queda pendiente.
>
> El [primer ajuste](evidencias/sonar-s10-3cf270b/README.md) eliminó el aviso de fiabilidad en el análisis observado. Tras la [segunda revisión](evidencias/sonar-s10-d38cbe1/README.md) la duplicación era del 1,5 % y en [e09a509](evidencias/sonar-s10-e09a509/README.md) volvió al 0 %. El Gate de esa última medición falló por 435 incidencias nuevas desde el 18/11. El perfil Java cambió entre ejecuciones. No se puede atribuir la variación de avisos solo al código ni extrapolar el resultado a la versión conjunta. Se priorizaron la validación del correo, la trazabilidad de los errores y la legibilidad de las pruebas. Las decisiones pendientes se revisarán sobre la versión de entrega.

> **15/12/2026 · S10, línea base.** [Medición de 5e25769 y verificación local de 676f072](evidencias/sonar-s10-5e25769/README.md). El último Gate medido falló con 27 incidencias nuevas, un bug y 39 code smells. El servidor mostró un máximo de cinco code smells. Los valores de S8 y S9 se conservan como históricos. En ese momento aún no se había analizado la rama de calidad.

> **Actualización del 14/12/2026.** El [resultado del Hito 3](#97-resultado-del-hito-3)
> recoge la verificación posterior al mantenimiento. Los apartados iniciales
> conservan los objetivos y las decisiones de la entrega intermedia.

> **Objetivo:** definir de forma preliminar qué entendemos por calidad en el proyecto, qué problemas, limitaciones y deuda técnica conocemos y qué acciones se irán realizando durante su evolución.

Esta versión inicial se prepara antes de la entrega intermedia con carácter formativo. **El Plan de Calidad se evaluará íntegramente en la entrega final**, una vez incorporadas las evidencias de Sonar y la evolución del proyecto.

> **Actualización de estados — 20/10/2026:** se conservan responsables y fechas
> del plan inicial. La actualización anterior fue aprobada por Alex e integrada
> mediante [#31](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/31). La reconciliación posterior fue
> aprobada por Alex e integrada en [#37](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/37) el 20/10/2026.
> Esta nota registra hechos comprobados, no la aceptación final de toda la entrega.

> **Ampliación integrada del 20/10:** validación de email y documento,
> normalización y límites revisados por Alex e integrados en [#36](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/36).
> Se actualizan las tablas con las mejoras resueltas y los límites aún vigentes.
> Reglas actuales y límites: [decisiones](../decisions/registro-usuarios.md).

> **Revisión de S6 — 06/12/2026:** #11 y #12 están integradas en `main`
> (PR #39, aprobada por Alberto el 02/12). Se incorporan las pruebas: casos,
> pruebas implementadas, defecto deliberado y pruebas débiles en el
> [Plan de Pruebas](../testing/TEST_PLAN.md) (#41). Se conservan las fechas y resultados anteriores.

> **S8 · 12/12/2026.** La [línea base con JaCoCo](evidencias/sonar-s8/README.md)
> complementa el análisis preliminar de la [PR #45](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/45).
> En `04a014b`, Sonar registró un 94,9 % de cobertura global. El Quality Gate sigue
> en **Failed**. Esta medición precede al mantenimiento de la [issue #46](https://github.com/albertojramosf06-source/ForjaBiteCompany/issues/46).

## 1. Identificación

- **Equipo / empresa:** ForjaBiteCompany
- **Fecha:** 17/10/2026
- **Versión original:** 0.1 (17/10/2026).
- **Revisión:** 0.2 (20/10/2026), integrada por #37 tras revisión de Alex.
- **Revisión:** 0.3 (06/12/2026), revisión de S6 (#41).
- **Nota de mantenimiento:** las verificaciones posteriores se registran en la base técnica y AI_USAGE; esta tabla conserva las fechas originales.
- **Responsable de mantener el plan:** Carlos Ramos Cabañas
- **Iteración citada en el plan inicial:** Iteration 3, Oct 14 - Oct 26.
  El Project configura inicio 14/10 y duración 14 días; la discrepancia de fechas
  queda pendiente de acuerdo en #34. No se cambia el calendario del equipo.

---

## 2. Alcance del Plan de Calidad

Este plan se aplica al estado actual del proyecto y se irá actualizando a medida que se incorporen nuevas técnicas y herramientas.

En este momento se centra en:

- fiabilidad básica de los flujos funcionales;
- mantenibilidad de la arquitectura;
- coherencia entre modelo, código y documentación;
- gestión correcta de configuración e integración;
- visibilidad y seguimiento de deuda técnica, limitaciones y problemas conocidos;
- protección de credenciales y datos sensibles;
- preparación para las sesiones posteriores de pruebas, verificación automatizada, cobertura, Sonar y mantenimiento de la calidad.

> En esta versión inicial todavía no se establecen objetivos de cobertura ni resultados de Sonar, ya que estas técnicas se introducirán en sesiones posteriores.
>
> Esta versión se revisa en la entrega intermedia con finalidad formativa; la dimensión de **Calidad se evalúa al 100 % en la entrega final**.

---

## 3. Objetivos de calidad

### 3.1. Fiabilidad

Objetivo:

> Los flujos funcionales implementados deben poder ejecutarse de forma repetible y sin errores no controlados.

Criterios actuales:

- la aplicación arranca correctamente desde `main`;
- el build desde limpio finaliza correctamente;
- los datos persistentes se guardan y recuperan correctamente;
- las entradas inválidas reciben un tratamiento controlado;
- los errores conocidos no se ocultan.

---

### 3.2. Mantenibilidad

Objetivo:

> El código debe mantener una estructura comprensible y coherente con la arquitectura definida.

Criterios actuales:

- separación clara entre Controller, Service, Repository y entidades;
- la lógica de negocio no se concentra en los controladores;
- las clases y métodos tienen responsabilidades acotadas;
- las issues se mantienen con un alcance razonable;
- los cambios incluidos en una PR son comprensibles y están relacionados con su issue;
- las decisiones técnicas relevantes quedan documentadas.

---

### 3.3. Trazabilidad y configuración

Objetivo:

> Todo cambio relevante debe poder seguirse desde su requisito o issue hasta su integración.

Criterios actuales:

- cada funcionalidad relevante tiene issue;
- las ramas siguen la convención del proyecto;
- existe una Pull Request para integrar cambios;
- otra persona revisa la PR;
- `main` no recibe cambios directos injustificados;
- GitHub Project refleja el estado real del trabajo;
- la versión entregada puede identificarse y recuperarse.

---

### 3.4. Seguridad básica

Objetivo:

> El repositorio no debe contener información sensible ni configuraciones inseguras evidentes.

Criterios actuales:

- no se versionan contraseñas;
- no se versionan tokens;
- no se incluyen códigos temporales de autenticación;
- no se incluyen datos personales innecesarios;
- los archivos locales o sensibles se excluyen mediante `.gitignore` cuando corresponda.

---

### 3.5. Usabilidad mínima

Objetivo:

> La interfaz puede ser sencilla, pero debe permitir demostrar correctamente los casos de uso implementados.

Criterios actuales:

- los flujos principales son accesibles;
- los formularios muestran los campos necesarios;
- los mensajes de error son comprensibles;
- el resultado de una operación puede comprobarse;
- la demo puede repetirse desde una versión recuperada de `main`.

---
## 4. Problemas, limitaciones y aspectos pendientes

| Aspecto pendiente | Tipo | Acción prevista | Responsable | Estado |
|---|---|---|---|---|
| Modelo de usuario provisional: el diagrama del cliente incluye login, contraseña y dirección; el registro actual guarda email, nombre, apellidos, DNI español o pasaporte con país emisor, rol (#11) y contraseña cifrada (#12); el email hace de login de forma provisional | Diseño / Dependencia | Trasladar al cliente las dudas de #15 y actualizar el modelo y `docs/diagrams` según su respuesta | Jorge (portavoz) | Pendiente |
| Se solicita y almacena un documento de identidad, cuya necesidad no ha confirmado el cliente | Seguridad básica | Confirmar con el cliente (#15) si es necesario el documento; la validación pedida por Jorge no sustituye esa respuesta | Equipo | Pendiente |
| Adaptación de AI-01 a la plantilla oficial (carencia detectada el 17/10) | Documentación | Completar `docs/ai/AI-01-hito-funcional.md` con la plantilla | Jorge (Carlos aporta Verificación y Revisión) | Resuelto: [#28](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/28), integrada el 20/10 |
| README con estado "Sprint 0" (carencia detectada el 17/10) | Documentación | Actualizar el estado y revisar las instrucciones antes de la entrega | Diego | Estado corregido en [#30](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/30), integrada el 20/10; estilos y validaciones integrados en #36; reconciliación documental integrada en #37 |
| Riesgo inicial de cambios sin revisión en `main` (`protected: false`) | Configuración | GitHub confirmó `protected: true` el 16/12/2026. Se mantiene la revisión humana según el [Plan de Configuración](../plan-gestion-configuracion.md). | Alberto | Protección activa |
| Construcción de `main` tras cada integración | Integración | Ejecutar `.\mvnw.cmd clean verify` antes y después de cada merge | Todo el equipo | Agente: clean verify en main `1258bb7`, 20/10, 22 pruebas correctas; se conserva la comprobación humana del 17/10. Carlos: clean verify en main `877f0e1`, 06/12, 55 pruebas correctas (el primer intento dio 15 errores porque VS Code compilaba a la vez en `target`; repetido sin tocar archivos, correcto) |
| Pruebas débiles detectadas en la revisión de S6: solo comprueban el tipo de excepción o mezclan objetivos ([TEST_PLAN §7](../testing/TEST_PLAN.md)) | Pruebas | Corregirlas para que fallen por la razón correcta. Las nueve que quedaban ya comprueban el mensaje, prueban una sola cosa o preparan antes los datos, y se ha comprobado con un defecto deliberado | Carlos | Resuelto: [#76](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/76), integrada el 16/12/2026 (issue #57) |
| Información sensible en el repositorio | Configuración | Revisar `.gitignore` y el diff antes de cada commit; `application.properties` solo contiene la configuración H2 de laboratorio | Todo el equipo | Revisado 17/10 |

---

## 5. Deuda técnica conocida

Registrar únicamente deuda que el equipo conoce y ha decidido posponer de forma consciente.

| Deuda técnica | Motivo por el que se pospone | Prioridad | Acción futura |
|---|---|---|---|
| Validaciones de email y DNI ausentes en #25 (deuda histórica resuelta en #36) | Se pospusieron al acotar el primer incremento; Jorge autorizó después ampliarlas | Media (histórica) | Formato y normalización de email, límites y letra/unicidad de DNI implementados y probados; no implica reglas definitivas del cliente |
| Pasaportes con regla básica de 1 a 32 letras/cifras y país ISO; sin autenticidad ni formato oficial por país | Alcance básico aceptado por Jorge para pasaportes extranjeros | Media | Concretar con el cliente reglas por país si se necesitan |
| Sin verificación de buzón ni identificación de la misma persona con documentos distintos | No se implementa una comprobación de identidad | Media | Acordar el nivel de verificación antes de ampliar el alcance |
| Formulario documental dependiente de JavaScript | El selector muestra solo los campos del documento elegido | Baja | Valorar alternativa sin JavaScript si se requiere |
| Sin migración para una BD antigua persistente | H2 actual es temporal y el nuevo esquema se crea al arrancar | Baja | Preparar migración antes de utilizar datos duraderos de un esquema anterior |
| Base de datos H2 en memoria: los datos se pierden al parar la aplicación | Es la base de datos de laboratorio de S4 y basta para demostrar la persistencia | Baja | Valorar una base de datos persistente cuando el proyecto lo necesite |
| `ddl-auto=update`, `show-sql=true` y consola H2 activados | Facilitan el desarrollo; no son configuración de producción (S4 diap. 15) | Baja | Mantenerlos solo para desarrollo y revisarlos antes de la entrega final |
| Inicio de sesión básico (#12): sin protección CSRF y sin renovar el identificador de sesión. El cierre de sesión está implementado desde la #5 | Se cubre lo que pide #12, sin Spring Security completo. Los servicios comprueban en cada operación el usuario y su rol | Media | Valorar Spring Security completo para la protección CSRF y la renovación de la sesión |
| Un email solo puede tener un rol: sin doble rol (provisional, #11) | Depende de la respuesta de #15 | Media | Revisar el rol si el cliente permite el doble rol |

> La deuda técnica no es un error oculto. Debe ser visible, justificada y planificada.

---

## 6. Criterios de revisión actuales

Antes de considerar una issue lista para integrarse, se comprobará:

- [ ] tiene criterios de aceptación;
- [ ] el cambio es trazable y está correctamente aislado cuando corresponde;
- [ ] el código compila;
- [ ] el proyecto ejecuta el build acordado;
- [ ] existe una Pull Request cuando el cambio vaya a integrarse en `main`;
- [ ] otra persona ha revisado el cambio;
- [ ] el equipo comprende los cambios realizados;
- [ ] la documentación afectada está actualizada;
- [ ] el modelo está actualizado cuando corresponde;
- [ ] el uso relevante de IA está declarado;
- [ ] no se han incluido credenciales o datos sensibles.

---

## 7. Acciones iniciales antes de la entrega intermedia

| Acción | Responsable | Fecha límite | Estado |
|---|---|---|---|
| Comprobar `main` desde limpio | Carlos | 17/10/2026 | Hecho |
| Cerrar e integrar el Hito 1 | Jorge (revisión: Carlos) | 20/10/2026 | Implementación integrada en [#25](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/25), 17/10; ficha integrada en [#28](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/28), 20/10. No equivale al cierre de toda la entrega |
| Completar `AI-01-hito-funcional.md` | Jorge (Carlos: Verificación y Revisión) | 20/10/2026 | Hecho: [#28](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/28), revisión de Carlos e integración el 20/10 |
| Añadir la skill S5 "Review change before integration" a `AGENTS.md` | Alex | 20/10/2026 | Hecho: [#29](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/29), integrada el 20/10 |
| Revisar README y documentación | Diego | 20/10/2026 | README y AI_USAGE integrados en [#30](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/30), 20/10; ampliación #36 integrada; reconciliación integrada en #37 |
| Actualizar modelo/diagramas | Jorge | 15/10/2026 | Hecho (`docs/diagrams/registro-usuarios.md`) |
| Revisar problemas pendientes y deuda técnica | Carlos | 17/10/2026 | En curso (este plan) |
| Poner el Project al día y replanificar el resto de issues | Alberto | 20/10/2026 | #16 cerrada y Done; #32–#33 descartadas; #34 Ready para replanificar. Acuerdos de responsables/iteraciones pendientes |
| Identificar versión intermedia | Jorge | 21/10/2026 | Código integrado identificado: `1258bb7289c49d898336e8163368434afc24afd4`. #33 cerrada como no prevista; no se declara creada una release ni un tag |
| Preparar demo | Todo el equipo | 20/10/2026 | #32 descartada por Jorge como tarea adicional; la demostración se abordará en la defensa. Jorge confirma funcionamiento de aplicación y H2; no se afirma ensayo colectivo |

---

## 8. Preparación para el siguiente bloque de trabajo

Antes de la Sesión 6, el equipo debería identificar:

- **Flujo más crítico:** registro de usuarios (`/usuarios/registro` → `UsuarioController` → `UsuarioService.registrarUsuario`).
- **Comportamientos más propensos a fallo:** email repetido (también en registros simultáneos, controlado por la restricción única de la base de datos) y campos vacíos o con solo espacios.
- **Entradas válidas:** email válido no registrado, nombre y apellidos no vacíos y documento válido no repetido. Para pasaporte, país obligatorio.
- **Entradas inválidas:** obligatorios `null`/vacíos/espacios, email incorrecto o duplicado, longitudes excesivas, DNI incorrecto/repetido y pasaporte sin país válido o con número inválido/repetido.
- **Casos límite:** normalización y duplicados simultáneos; 255/256 caracteres en nombre y apellidos, 64/65 en parte local del email, 32/33 en pasaporte; mismo pasaporte con países distintos. La revisión de pruebas incluye límites y dos peticiones concurrentes con el mismo email, además de error de integridad del controlador. No se declara cobertura exhaustiva ni una prueba de carga.
- **Zonas que necesitarán mayor verificación:** las validaciones de `UsuarioService` y la gestión de errores de `UsuarioController`.

Estos elementos servirán como punto de partida para:

- **S6:** diseño e implementación de pruebas con JUnit;
- **S7:** verificación automatizada con Maven, Surefire y JaCoCo;
- **S8:** análisis de calidad con Sonar;
- **Hito 2:** pruebas y verificación con IA agéntica.

El equipo deberá incorporar estas actividades a sus propios sprints o iteraciones, de acuerdo con su planificación y estado real del proyecto.

Resultado de S6 (06/12/2026): casos, pruebas y defecto deliberado en el [Plan de Pruebas](../testing/TEST_PLAN.md).

## 9. Análisis de calidad con Sonar — S8 y S9

### 9.1. Identificación del análisis

- **Equipo / empresa:** ForjaBiteCompany.
- **Responsable del análisis:** Diego.
- **Fecha:** 09/12/2026.
- **Rama de trabajo:** `docs/sonar-calidad-s8`.
- **Rama analizada en Sonar:** `main`.
- **Commit analizado:** `877f0e1e7ad6fd609839b926d96bfbdf9cfc7997`.
- **Project Key:** `ForjaByte-Company`.
- **Quality Gate:** `PlayTime-Code-Gate`.
- **Quality Profile Java:** `Perfil_AlquilaYa`.
- **Quality Profile XML:** `Sonar way`.
- **Estado del análisis:** Preliminar (09/12/2026, sin cobertura). La línea base con la cobertura de JaCoCo es la del 12/12/2026 (#49), en 9.3.
- **Actualización del 12/12/2026:** Carlos, a partir de las revisiones de Jorge y Alberto en la #45.

---

### 9.2. Ejecución del análisis

Para realizar el análisis de calidad se ha utilizado el servidor SonarQube proporcionado por la UCLM, accediendo mediante la VPN de la universidad.

Se ha actualizado el repositorio y se ha creado una rama específica para documentar los resultados sin modificar directamente `main`.

Los comandos utilizados han sido:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd org.sonarsource.scanner.maven:sonar-maven-plugin:sonar "-Dsonar.projectKey=ForjaByte-Company" "-Dsonar.host.url=http://172.20.48.132:9000"
```

La compilación y el análisis finalizaron correctamente según la ejecución realizada.

Se utilizó el nombre completo del plugin debido a que Maven no encontraba el prefijo `sonar`.

La autenticación se realizó mediante la variable de entorno `SONAR_TOKEN`, sin incluir credenciales en el repositorio.

Desde la #49 el plugin y la configuración de Sonar están en el `pom.xml`, así que los siguientes análisis se lanzan con `.\mvnw.cmd clean verify` y `.\mvnw.cmd sonar:sonar` ([procedimiento](evidencias/sonar-s8/README.md)). El análisis publica en el panel compartido: hay que coordinarlo con el equipo.

---

### 9.3. Resultados del análisis de calidad

La tabla conserva las mediciones de S8. El §9.7 compara la línea base del 12/12 a las 10:13 con el análisis del 13/12 a las 17:41.

| Indicador | 18/11/2026 13:48 (commit no registrado) | 09/12/2026 (`877f0e1`, Diego) | 12/12/2026 (`04a014b`, Jorge, con JaCoCo) |
|---|---|---|---|
| Quality Gate | FAILED | FAILED | FAILED |
| Seguridad | A | A | A |
| Fiabilidad | C | C | C |
| Mantenibilidad | A | A | A |
| Bugs | 1 | 1 | 1 |
| Code Smells | 8 | 13 | 13 |
| Incidencias totales | 9 | 14 | 14 |
| Incidencias de seguridad | 0 | 0 | 0 |
| Security Hotspots | 0 | 0 | 0 |
| Cobertura registrada | 0,0 % | 0,0 % | 94,9 % |
| Duplicación | 0,0 % | 0,0 % | 0,0 % |
| Incidencias aceptadas | 0 | 0 | 0 |
| Condiciones incumplidas | 1 | 3 | 3 |
| Líneas de código | No registrado | 409 | 524 |
| Esfuerzo estimado | No registrado | 150 min en total, 130 de mantenibilidad (ver §9.7) | No registrado |

En la línea base del 12/12 se detectaron 14 incidencias, de las cuales una corresponde a un problema de fiabilidad y las otras 13 están relacionadas con la mantenibilidad del código.

El análisis del 18/11/2026 sale del historial de Sonar ([captura 11](evidencias/sonar-s8/11-historial.jpg)); su commit no está registrado. Del 18/11 al 09/12 los Code Smells pasan de 8 a 13. Esta comparación corresponde a versiones diferentes del proyecto y no a una intervención de mantenimiento aislada.

El 09/12 la cobertura registrada era del 0,0 % porque Sonar todavía no importaba el informe de JaCoCo. El 12/12 (#49) ya lo importa y registra un 94,9 %; las incidencias no cambian (14 en los dos análisis).

Las líneas de código pasan de 409 («Project Information», [captura 08](evidencias/sonar-s8/08-project-information.png)) a 524 ([captura 09](evidencias/sonar-s8/09-cobertura-global.jpg)) sin cambios en el código de producción entre `877f0e1` y `04a014b`. La diferencia no está explicada: puede deberse a la versión del scanner o a los archivos incluidos en el análisis.

---

### 9.4. Interpretación del Quality Gate

El Quality Gate utilizado por el proyecto es `PlayTime-Code-Gate`.

Actualmente no se cumplen las siguientes condiciones:

| Condición | Resultado | Límite permitido | Estado |
|---|---|---|---|
| Incidencias nuevas | 6 | 0 | FAIL |
| Bugs | 1 | 0 | FAIL |
| Code Smells | 13 | 10 | FAIL |

El Quality Gate establece las condiciones que debe cumplir el proyecto para superar el análisis de calidad.

El Quality Profile establece las reglas que se aplican durante el análisis del código.

No se han realizado modificaciones en el Quality Gate ni en los perfiles de calidad para alterar los resultados obtenidos.

El 12/12 (#49) y el 13/12 tras el mantenimiento se incumplieron las mismas tres condiciones.

---

### 9.5. Incidencias detectadas y priorización inicial (09/12)

| Regla | Problema detectado | Archivo / localización | Tipo | Prioridad propuesta |
|---|---|---|---|---|
| `java:S5998` | Expresión regular que puede provocar un desbordamiento de pila con entradas grandes | `UsuarioService.java`, línea 16 | Bug | Alta |
| `java:S3776` | Complejidad cognitiva de 20, superior al máximo de 15 | `UsuarioService.java`, método `registrar()` (línea 40) | Code Smell | Alta |
| `java:S2699` | Prueba sin aserciones | `RentalPlatformApplicationTests.java`, línea 10 | Code Smell | Baja (ver decisión en 9.6) |
| `java:S107` | Constructor con 8 parámetros, superior al máximo de 7 | `Usuario.java`, línea 50 | Code Smell | Media |
| `java:S107` | Método con 8 parámetros | `UsuarioService.java`, método `registrar()` (línea 40) | Code Smell | Media |
| `java:S1192` | Literal `registro` repetido 4 veces | `UsuarioController.java`, línea 37 | Code Smell | Media |
| `java:S1192` | Literal `error` repetido 4 veces | `UsuarioController.java`, línea 54 | Code Smell | Media |
| `java:S5778` | Lambdas con varias operaciones que pueden lanzar excepciones (4 incidencias) | `UsuarioServiceTests.java`, líneas 99, 101, 107 y 109 | Code Smell | Media |
| `java:S5843` | Expresión regular con complejidad superior a la permitida | `UsuarioService.java`, línea 16 | Code Smell | Media |
| `java:S6353` | Sintaxis mejorable de una expresión regular | `UsuarioService.java`, línea 68 | Code Smell | Baja |
| `java:S1874` | Uso obsoleto de `Locale` | `UsuarioController.java`, línea 30 | Code Smell | Baja |

Las incidencias repetidas en las pruebas se han agrupado en una misma fila para facilitar su interpretación.

La distribución de las incidencias de mantenibilidad es:

- **Impacto alto:** 4 incidencias.
- **Impacto medio:** 7 incidencias.
- **Impacto bajo:** 2 incidencias.

Se propone dar prioridad a los problemas que puedan afectar al funcionamiento del registro de usuarios, a la comprensión del código y a la calidad de las pruebas.

Las reglas se identifican por el mensaje de cada incidencia en las capturas 04 a 07. Las líneas corresponden al commit analizado (`877f0e1`). Las decisiones sobre cada incidencia están en 9.6.

---

### 9.6. Registro de incidencias y decisiones

| Regla | Problema (por qué aparece) | Impacto | Propuesta | Decisión | Evidencia | Resultado | Responsable |
|---|---|---|---|---|---|---|---|
| `java:S5998` | La expresión del email (línea 16) tiene una repetición que puede desbordar la pila con entradas muy grandes | Fiabilidad. Riesgo real bajo: el email se limita a 255 caracteres antes de aplicar la expresión (`comprobarLongitud`, línea 54) | Revisar la expresión y comprobarla con entradas válidas, inválidas y largas | Modificar: no se corrige en S8 porque el límite de longitud acota el riesgo. Se valora junto con `java:S5843` después del Hito 3 | Captura 04; `UsuarioService`, líneas 54 y 58 | Abierta | Equipo |
| `java:S3776` | `registrar()` (línea 40) concentra todas las validaciones con `if` anidados y secuencias de `\|\|` | Mantenibilidad alta: el método es difícil de leer y de cambiar, y lo usan inquilinos y propietarios | Dividir el método en métodos más pequeños | Aceptar: es la intervención del Hito 3 | Capturas 04 y 05; [#46](https://github.com/albertojramosf06-source/ForjaBiteCompany/issues/46), [#47](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/47) | Resuelta en #47. Sonar muestra *Fixed* el 13/12 (§9.7) | Diego |
| `java:S2699` | `contextLoads` (línea 10) no tiene aserciones | Bajo: es una prueba de arranque, falla si el contexto de Spring no carga | Añadir una comprobación si aporta valor | Rechazar: se mantiene como prueba de arranque, como decide el [TEST_PLAN §7](../testing/TEST_PLAN.md) | Captura 06; TEST_PLAN §7 y §10.4 | Justificada, sin cambios | Carlos |
| `java:S107` | El constructor de `Usuario` (línea 50) y `registrar()` (línea 40) reciben 8 parámetros | Mantenibilidad media | Agrupar los datos en un objeto | Modificar: se pospone, porque agrupar los datos es un cambio de diseño mayor (la alternativa A del Hito 3, descartada por su alcance). Queda como deuda conocida | Capturas 04 y 05; AI-03 | Abierta | Equipo |
| `java:S1192` | Los literales `"registro"` (línea 37) y `"error"` (línea 54) se repiten 4 veces en `UsuarioController` | Mantenibilidad media: cambiar un nombre obliga a tocar varios sitios | Usar constantes | Aceptar: corrección sencilla, pendiente; no se hace en S8 | Captura 06 | Abierta | Equipo |
| `java:S5778` | 4 lambdas de `assertThrows` en `UsuarioServiceTests` (líneas 99, 101, 107 y 109) calculan el dato dentro (`"a".repeat(...)`) además de llamar al servicio | Bajo: aquí `repeat` no lanza excepciones, pero la prueba queda menos clara | Sacar el dato a una variable antes del `assertThrows` | Aceptar: pendiente, recogida en el [TEST_PLAN §10.4](../testing/TEST_PLAN.md) | Capturas 06 y 07 | Abierta. AI-03 registra otro caso en CP-33 (§9.7) | Carlos |
| `java:S5843` | La expresión del email (línea 16) tiene una complejidad de 21, por encima de 20 | Mantenibilidad media: difícil de leer y revisar | Simplificar la expresión | Modificar: se trata junto con `java:S5998`, que afecta a la misma expresión, después del Hito 3 | Captura 04 | Abierta | Equipo |
| `java:S6353` | La expresión del DNI (línea 68) usa `[0-9]` en lugar de `\d` | Bajo: legibilidad | Usar `\d` | Aceptar: cambio sencillo, pendiente | Captura 05 | Abierta | Equipo |
| `java:S1874` | `new Locale("", codigo)` (línea 30) está obsoleto en versiones recientes de Java | Bajo: hoy funciona | Sustituirlo por una alternativa no obsoleta | Modificar: `Locale.of` no existe en Java 17, la versión del proyecto; si se corrige, con `new Locale.Builder().setRegion(codigo).build()`. Pendiente | Captura 05 | Abierta | Equipo |
| Cobertura (sin regla) | Sonar registraba un 0,0 % porque no importaba el informe de JaCoCo | No permitía relacionar la calidad con las pruebas | Configurar JaCoCo e importar su XML en Sonar | Aceptar | Capturas 09 a 12; [#44](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/44), [#49](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/49) | Resuelta el 12/12/2026: 94,9 % | Alejandro y Jorge |

**Decisión de S8:** no se corrige ninguna incidencia en esta sesión; la S8 (diap. 25) plantea la corrección solo «si se corrige». El Hito 3 (#46) tomó como referencia la medición del 12/12/2026 a las 10:13.

No se han realizado correcciones sobre el código durante este análisis preliminar. Las acciones propuestas tienen como objetivo orientar las siguientes actividades de mantenimiento.

Se ha utilizado ChatGPT como apoyo para interpretar los resultados, proponer prioridades y redactar la actualización del Plan de Calidad. Las propuestas deberán ser revisadas y aprobadas por el equipo.

En la actualización del 12/12/2026, Claude identificó las reglas a partir de los mensajes de las capturas y propuso una decisión para cada incidencia; Carlos lo revisó todo y fijó la decisión final del registro.

---

### 9.7. Resultado del Hito 3

La [issue #46](https://github.com/albertojramosf06-source/ForjaBiteCompany/issues/46) buscaba reducir la complejidad cognitiva de
`UsuarioService.registrar()` de 20 a 15 o menos manteniendo el comportamiento
del registro de inquilinos y propietarios. Diego aprobó la alternativa B el
12/12 y extrajo la validación del documento a `validarDocumento()` en
[`68d17da`](https://github.com/albertojramosf06-source/ForjaBiteCompany/commit/68d17da). Frente a introducir objetos de valor, esta
refactorización preventiva permitía conservar la entidad, los formularios y
el orden de las validaciones. La [PR #47](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/47) se integró el 12/12
con un comentario de Carlos y sin aprobación formal en GitHub.

| Indicador | Antes · 12/12, 10:13 | Después · 13/12, 17:41 |
|---|---|---|
| Código analizado | [`04a014b`](https://github.com/albertojramosf06-source/ForjaBiteCompany/commit/04a014b) · Jorge | [`ffe1a8a`](https://github.com/albertojramosf06-source/ForjaBiteCompany/commit/ffe1a8a) · Alberto |
| `java:S3776` en `registrar()` | 20, límite 15 | *Fixed*, dentro del límite |
| Incidencias de mantenibilidad de impacto alto | 4 | 3 |
| Bugs / Code Smells | 1 / 13 | 1 / 13 |
| Cobertura global de Sonar / duplicación | 94,9 % / 0 % | 94,9 % / 0 % |
| Quality Gate | Failed | Failed |

La [línea base de Jorge](evidencias/sonar-s8/README.md) y el
[panel posterior](https://github.com/albertojramosf06-source/ForjaBiteCompany/blob/b8faecd02843c54ce12875640d301ae8b31486ac/docs/quality/evidencias/hito3/01-overview.jpg) corresponden al mismo proyecto.
Según [AI-03, §9](https://github.com/albertojramosf06-source/ForjaBiteCompany/blob/b8faecd02843c54ce12875640d301ae8b31486ac/docs/ai/AI-03-hito-mantenimiento-calidad.md),
se mantuvieron el perfil Java `Perfil_AlquilaYa` y el Gate `PlayTime-Code-Gate`.
La [captura de S3776](https://github.com/albertojramosf06-source/ForjaBiteCompany/blob/b8faecd02843c54ce12875640d301ae8b31486ac/docs/quality/evidencias/hito3/02-s3776-cerrada.jpg) acredita el cierre de la
incidencia. El valor exacto posterior por método no figura en esa captura.

**Regresión.** El riesgo principal era perder el país emisor que devuelve el
nuevo método. En [UsuarioServiceTests](../../src/test/java/es/uclm/rental_platform/service/UsuarioServiceTests.java),
`normalizarEmailNombreYDocumento` comprueba que un DNI con país vacío recibe
`ES`. `pasaporteNormalizadoYUnicoPorPais` comprueba que `fr` se guarda como
`FR` y se rechaza el duplicado. El 14/12 se reprodujo en un clon limpio de
`ffe1a8a` el resultado del 13/12 con `.\mvnw.cmd clean verify`: 59 pruebas,
0 fallos, 0 errores y 0 omitidas. JaCoCo cubrió 131/141 líneas y 56/56 ramas.

**Deuda restante.** CP-33 ya existía en la línea base de la #49. Al filtrar
por fecha de creación del 12 al 14/12, Diego encontró [un único aviso reciente
en Sonar](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/52#issuecomment-7709199440),
`java:S5778` en `UsuarioServiceTests` (CP-33, línea 357). La lambda de
`assertThrows` prepara el texto con `repeat(73)` y llama a `iniciarSesion`.
Para aislar la operación comprobada conviene preparar la contraseña antes
de la lambda y mantener la aserción del mensaje. La fecha del aviso no
demuestra que el refactor lo causara. Al cerrarse S3776 y registrarse este
aviso, el recuento se mantiene en 13 Code Smells.

El [aviso de la expresión regular](https://github.com/albertojramosf06-source/ForjaBiteCompany/blob/b8faecd02843c54ce12875640d301ae8b31486ac/docs/quality/evidencias/hito3/03-issues-usuarioservice.jpg)
(`java:S5998`) continúa abierto. El límite de 255 caracteres acota el riesgo
y queda pendiente revisar la expresión junto con `java:S5843`. El Gate sigue
fallando por las tres condiciones del §9.4.

**Esfuerzo estimado.** Según la [comprobación de Diego del 14/12](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/52#issuecomment-7709287534),
el total incluye 20 minutos del bug de fiabilidad en ambas mediciones.

| Medición | Esfuerzo total | Mantenibilidad | Bug |
|---|---:|---:|---:|
| 09/12 | 150 min | 130 min | 20 min |
| Tras el mantenimiento | 145 min | 125 min | 20 min |

La reducción neta de cinco minutos concuerda con el cierre de S3776
(−10 min) y la nueva detección de S5778 (+5 min).

**Ejecución intermedia.** La referencia
anterior al cambio es la captura de las 10:13 del 12/12. El
[historial](https://github.com/albertojramosf06-source/ForjaBiteCompany/blob/b8faecd02843c54ce12875640d301ae8b31486ac/docs/quality/evidencias/hito3/04-actividad.jpg) muestra otra ejecución a las 18:22
registrada con `c3336a3`. [Diego confirmó en la #50](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/50#issuecomment-7708846270)
que se analizó la copia local con el cambio antes de crear `68d17da` a las
18:32. Por ello se conserva la comparación entre las mediciones de las
10:13 del 12/12 y las 17:41 del 13/12.

---

### 9.8. Acciones de calidad

| Acción | Responsable | Estado |
|---|---|---|
| Conectar con el servidor SonarQube | Diego | Hecho |
| Ejecutar el análisis preliminar | Diego | Hecho |
| Obtener las métricas de calidad | Diego | Hecho |
| Identificar las principales incidencias | Diego | Hecho |
| Actualizar el Plan de Calidad | Diego y Carlos | Integrado el 13/12 (#45) |
| Incorporar las evidencias al repositorio | Diego | Hecho |
| Configurar JaCoCo | Alejandro | Hecho (#44, 09/12/2026) |
| Repetir el análisis con cobertura | Jorge | Hecho (#49, 12/12/2026): 94,9 % |
| Revisar y aprobar las prioridades propuestas | Equipo | Decisiones de §9.6 registradas en #45, revisada por Alberto |
| Seleccionar la intervención del Hito 3 | Equipo | Hecho: #46 (complejidad cognitiva de `registrar()`) |
| Comparar resultados antes y después del mantenimiento | Alberto y Jorge | Comparación documentada en §9.7. AI-03 integrada en #50 y #46 cerrada |
| Relacionar Sonar con las pruebas (TEST_PLAN §10.4) | Carlos | Hecho (#45) |

---

### 9.9. Evidencias del análisis


| Evidencia | Captura |
|---|---|
| Conexión VPN | [Ver captura](evidencias/sonar-s8/01-vpn.png) |
| Ejecución de Maven y Sonar | [Ver captura](evidencias/sonar-s8/02-maven-sonar.png) |
| Métricas generales y Quality Gate | [Ver captura](evidencias/sonar-s8/03-overview.png) |
| Incidencias detectadas I | [Ver captura](evidencias/sonar-s8/04-issues.png) |
| Incidencias detectadas II | [Ver captura](evidencias/sonar-s8/05-issues.png) |
| Incidencias detectadas III | [Ver captura](evidencias/sonar-s8/06-issues.png) |
| Incidencias detectadas IV | [Ver captura](evidencias/sonar-s8/07-issues.png) |
| Quality Gate y Quality Profiles | [Ver captura](evidencias/sonar-s8/08-project-information.png) |
| Cobertura global (12/12) | [Ver captura](evidencias/sonar-s8/09-cobertura-global.jpg) |
| Cobertura por archivo (12/12) | [Ver captura](evidencias/sonar-s8/10-detalle-cobertura.jpg) |
| Historial de análisis | [Ver captura](evidencias/sonar-s8/11-historial.jpg) |
| Evolución de la cobertura | [Ver captura](evidencias/sonar-s8/12-evolucion-cobertura.jpg) |
| Procedimiento del análisis con cobertura | [Ver README](evidencias/sonar-s8/README.md) |

La captura de ejecución de Maven corresponde a una
repetición posterior del análisis.

## 10. Revisión del plan

Este documento debe actualizarse cuando:

- cambie el alcance del proyecto;
- aparezcan nuevos problemas, limitaciones o dependencias relevantes;
- se detecte nueva deuda técnica;
- se incorporen pruebas;
- se obtenga una nueva línea base de Sonar;
- se introduzcan métricas o criterios nuevos;
- se cierre una acción de calidad relevante;
- se incorpore la cobertura de JaCoCo;
- se realicen intervenciones de mantenimiento.

### Revisión prevista inicialmente

- **Fecha / sesión:** Sesión 6 (inicio del bloque de pruebas).
- **Responsable:** Carlos Ramos Cabañas.

### Actualización de la sesión 8

- **Fecha:** 09/12/2026.
- **Responsable de la actualización:** Diego.
- **Actividad:** Análisis preliminar de calidad con SonarQube y actualización del Plan de Calidad.
- **Estado:** Integrada con #45 el 13/12/2026.

### Actualización del 12/12/2026

- **Responsable de la actualización:** Carlos.
- **Actividad:** Línea base con cobertura (#49), registro de incidencias con reglas y decisiones, Hito 3 (#46, #47) y TEST_PLAN §10.4, según las revisiones de Jorge y Alberto.
- **Estado:** Integrada con #45 el 13/12/2026.

Revisión hecha en S6 (06/12/2026, Carlos): se incorporan las pruebas (#41).

### Actualización del 14/12/2026

A petición de Jorge, Codex contrastó las evidencias del análisis de
Alberto con la línea base de #49. Se actualizan el registro de incidencias
y la comparación del §9.7. El cierre documental de AI-03 se integró mediante la
[PR #50](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/50).

### Próxima revisión prevista

- **Fecha / sesión:** Auditoría de la versión elegida para la entrega (S10).
- **Responsable de mantener el plan:** Carlos Ramos Cabañas.
- **Seguimiento de Sonar:** Diego, pendiente de coordinación con el equipo.
- **Objetivo:** Actualizar las métricas, revisar las incidencias y comparar los resultados antes y después de las intervenciones de mantenimiento.

---

## 11. Resumen

### 11.1. Resumen de la revisión anterior

Ahora mismo los objetivos de calidad del equipo son que el registro de usuarios funcione de forma fiable y repetible desde `main`, mantener la separación por capas y la trazabilidad issue → PR → revisión.

La limitación más importante es que el modelo de usuario es provisional y depende de las respuestas del cliente (#15), lo que afecta a las validaciones y al uso del DNI.

El 17/10 se identificó como prioridad completar AI-01; la ficha ya está integrada mediante #28. La ampliación #36 está integrada y el código se identifica por `1258bb7`, con 22 pruebas correctas.

#16 está cerrada; las tareas adicionales #32 y #33 fueron descartadas, no completadas. Quedan acuerdos de planificación en #34 y aclarar el acta de seguimiento; #35 recoge el seguimiento posterior.

Son decisiones o evidencias pendientes, no fallos de código que deban rellenarse por suposición. La nueva petición de preparar un PDF es material de estudio, no evidencia de un ensayo colectivo. Se conserva el historial y no se declara cerrada toda la entrega.

En la revisión de S6 (06/12/2026), #11 y #12 están integradas en `main` y el build da 55 pruebas correctas; el Plan de Pruebas recoge los casos, el defecto deliberado y las pruebas débiles pendientes.

### 11.2. Resumen actualizado — S8

Durante la sesión 8 se ha realizado un análisis preliminar de calidad mediante SonarQube sobre el proyecto ForjaBiteCompany.

Se han detectado 14 incidencias, correspondientes a 1 bug y 13 Code Smells. El proyecto presenta una valoración A en seguridad y mantenibilidad, y C en fiabilidad.

El Quality Gate no se supera debido a tres condiciones incumplidas. Se han identificado y priorizado los principales problemas y se han propuesto posibles acciones de mejora para las siguientes sesiones.

El 12/12/2026 (#49) Sonar ya importa la cobertura de JaCoCo (94,9 %) y el Quality Gate sigue en Failed por las mismas tres condiciones. Cada incidencia tiene regla, decisión y responsable (9.6). En S8 no se corrige ninguna: la intervención del Hito 3 (#46) se documenta en §9.7.

### 11.3. Resultado del mantenimiento — S9

La validación de documentos queda aislada en un método privado y Sonar
da por resuelta la incidencia de complejidad de `registrar()`. Pasan las
59 pruebas. Para S10 queda identificar la versión de entrega, verificarla
y revisar la deuda abierta junto con las evidencias de AI-03.
