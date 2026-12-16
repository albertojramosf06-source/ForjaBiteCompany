# Registro de uso de IA
Este documento recoge los usos relevantes de inteligencia artificial realizados durante el proyecto.

## S8 · Importación de cobertura en SonarQube — 12/12/2026

Jorge pidió comprobar si el equipo ya había conectado JaCoCo y Sonar, completar
la conexión y guardar evidencias para el Hito 3. Codex revisó las ramas publicadas,
la configuración de Alejandro en #44, el análisis preliminar de Diego en #45 y
las diapositivas 11 y 12 de S8. Se reutilizó el informe de JaCoCo existente.

Codex configuró Maven, ejecutó la verificación y preparó el escaneo. Jorge
introdujo el token en su equipo. Codex comprobó el registro de importación y
el panel del servidor, guardó las capturas y preparó la PR a petición de Jorge.
La [evidencia de S8](docs/quality/evidencias/sonar-s8/README.md) distingue la
cobertura local de la global y recoge las condiciones que siguen fallando.
Carlos aprobó la #49 y se integró el 12/12/2026.

## S9 · Seguimiento del Hito 3 — 14/12/2026

Jorge publicó su revisión de AI-03 en la [PR #50](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/50#pullrequestreview-6327129110)
y encargó a Codex actualizar el [Plan de Calidad](docs/quality/QUALITY_PLAN.md).
Codex comparó el cambio de Diego (#47), la línea base de Jorge (#49) y las
capturas de Alberto (#50). Verificó la regresión con Maven y documentó
el cierre de S3776, el estado del Quality Gate y la deuda pendiente.
Las mediciones de Sonar proceden de las ejecuciones ya registradas.

**15/12/2026.** A petición de Jorge, Codex contrastó las observaciones de Carlos
con las aclaraciones de Diego en #50 y #52 y con AI-03 integrada. Actualizó
el §9.7 para distinguir esfuerzo total y mantenibilidad, fechar la detección
de S5778 en CP-33 y explicar la ejecución intermedia. Queda la revisión humana.

## Publicación de la revisión conjunta — 20 de octubre de 2026

Jorge autoriza expresamente guardar y subir todo el paquete revisado y abrir una
PR desde su cuenta. Se incluyen documentación, informe consolidado y siete
pruebas nuevas, incluidos los archivos nuevos del informe y del test de error.
Se conservan las notas de trabajo local como historial del momento en que se
escribieron. El contenido publicado requiere revisión de otro integrante; Codex
no aprueba ni integra cambios. No se incluyen PDF, capturas, plantilla personal,
respaldos ni informes generados de target. Las 29 pruebas pasan y los enlaces
locales se han comprobado. La autorización de publicar sustituye la restricción
anterior de mantener este paquete únicamente en local.

## Revisión conjunta previa al material de defensa — 20 de octubre de 2026

Jorge pide consolidar la revisión y los arreglos, sin fragmentarlos en nuevas
rondas. Codex sincroniza main con #37 integrada y aísla el trabajo local en
`codex/revision-final-defensa`. Las notas siguientes son un historial fechado:
los estados de preparación no deben interpretarse como estados actuales.

- #37: aprobada por Alex e integrada; se actualizan las referencias de estado.
- README: recuperación de Git sin reset destructivo, explicando que una rama de
  respaldo no guarda modificaciones sin commit ni archivos nuevos.
- Pruebas: se añaden casos de email de 255/256 caracteres, ceros del DNI, tipo
  ausente, DNI duplicado en BD, petición sin documento, dos peticiones concurrentes
  y tratamiento de una excepción de integridad conservando los seis datos.
- No se cambia la lógica del registro, ni dependencias, estilos o puerto.
- Los acuerdos de #34, la duda sobre el acta y las respuestas del cliente siguen
  pendientes de decisiones humanas. No se inventan responsables ni fechas.
- Resultado: `.\mvnw.cmd clean verify`, BUILD SUCCESS; 29 pruebas, 0 fallos,
  0 errores y 0 omitidas. Verificados enlaces locales, bloques Markdown y diff.
- Informe consolidado: `docs/revision-conjunta-defensa.md`. Cambios sin commit,
  push ni PR durante esta revisión. Las pruebas previas de 22 siguen como historial.

## Reconciliación documental posterior a #36 — 20 de octubre de 2026

**Plan y autorización:** Jorge pide corregir primero las incoherencias antes de
crear el PDF de defensa y acepta el plan de actualización local. Codex revisa
README, AI-01, decisiones, modelo, Plan de Calidad, base técnica y Plan de
Configuración; registra los resultados aquí. No modifica el código ni GitHub.
**Estado comprobado:** #31 fue aprobada e integrada por Alex; #36 fue aprobada
por Alex e integrada el 20/10. Código main: `1258bb7289c49d898336e8163368434afc24afd4`.
Las entradas anteriores conservan los estados locales del momento en que se
escribieron; no describen propuestas todavía sin integrar. AI-01 distingue las
nueve pruebas originales de #25 de las 22 de la versión #36.
**Seguimiento:** #16 cerrada con evidencia; #32 y #33 cerradas como no previstas
por petición de Jorge, sin presentarlas como trabajo realizado. #34 Ready y #35
Backlog. La solicitud posterior de un PDF de estudio no reabre esas tareas.
Jorge confirma que probó la aplicación y H2 con éxito; no se inventan entradas
exactas, capturas ni una práctica colectiva de defensa. El acta no está localizada.
**Verificación de esta revisión documental:** `.\mvnw.cmd clean verify`, BUILD
SUCCESS, 22 pruebas, 0 fallos, 0 errores y 0 omitidas el 20/10/2026. Revisados
los ocho documentos, 19 enlaces locales, las diez secciones históricas de AI-01
y la ausencia de cambios de código. Diff sin errores de espacios.
**Estado de esta revisión:** solo local, sin commit, push, PR ni aceptación final.
Las revisiones previas de #31 y #36 no aprueban automáticamente estos cambios.

## Preparación de PR de estilos y validaciones — 20 de octubre de 2026

Jorge autoriza publicar los cambios locales después de revisarlos por pasos.
Codex prepara la rama `codex/registro-validaciones-estilos`, commit con identidad
JorgeMartinSanchez y PR para revisión de otro integrante. Las entradas anteriores
conservan el estado local en que se realizaron; esta autorización sustituye la
restricción anterior de no publicar. El agente no aprueba ni integra los cambios.
Verificación del conjunto: clean verify, 22 pruebas sin fallos, errores ni omitidas;
diff sin errores de espacios. Solo código, pruebas y documentación relacionados;
no se incorporan PDF, capturas ni respaldos personales. Limitaciones en decisiones.

## Simplificación de navegación — 20 de octubre de 2026

Jorge pide retirar la franja inferior de inicio y los accesos redundantes de las
capturas. Codex elimina el registro de la cabecera, ambos enlaces de volver al
inicio y el bloque inferior con otro acceso al formulario. Se conserva el botón
principal de registro y el logo enlazado al inicio, sin cambiar el envío del
formulario ni las validaciones. Se retiran las reglas CSS sin uso de esos bloques.
Cambios locales, sin publicar. Verificación: clean verify correcto, 22 pruebas
sin fallos, errores ni omitidas; diff sin errores de espacios y enlaces
restantes comprobados en las plantillas.

## Ajuste del selector documental — 20 de octubre de 2026

Jorge solicita elegir primero DNI o pasaporte y mostrar después los campos,
sin instrucciones visibles y manteniendo los estilos. Codex añade JavaScript
sencillo para revelar el número y, solo para pasaporte, el país. Los campos
ocultos se deshabilitan. El estado se restaura tras errores del servidor.
Se conservan las validaciones del servicio. Cambios solo locales.
Verificación: clean verify correcto, 22 pruebas sin fallos ni errores. En navegador
se comprobó el estado inicial oculto, DNI sin país y pasaporte con país y número;
estilos revisados. Instancia temporal en 8080 detenida tras la revisión.

## Validación de email y documentos — 20 de octubre de 2026

**Solicitante:** Jorge acepta el plan, solicita DNI español o pasaporte extranjero,
email y documento únicos y acepta validación básica de pasaportes sin formato
oficial por país. Pide conservar el trabajo en local.
**Herramienta:** Codex.
**Cambio:** normalización de email/documento, longitudes en servidor, DNI con
letra de control, país de pasaporte y unicidad compuesta en BD. Formulario,
modelo y decisiones actualizados. Sin nuevas dependencias ni cambios de puerto.
**Límites:** no verifica autenticidad ni buzón, no detecta misma persona con
varios documentos y no incluye migración de una BD antigua persistente.
**Verificación:** `.\mvnw.cmd clean verify`: BUILD SUCCESS, 22 pruebas,
0 fallos, 0 errores y 0 omitidas. Se comprueban normalización, emails incorrectos,
longitudes, DNI, pasaporte, duplicados en servicio y restricciones reales en BD,
además de peticiones web directas. Diff revisado sin errores de espacios.
**Estado:** cambios locales, sin commit, push, PR ni aprobación automática.

## Estilo común de inicio y registro — 20 de octubre de 2026

**Solicitante:** Jorge. Autoriza el plan visual y pide conservar todo en local.
**Herramienta:** Codex.
**Cambio:** inicio con presentación e ilustración SVG propia; ambas páginas
comparten CSS, paleta, cabecera, navegación, pie y estilos adaptables. Se conservan
rutas, campos, validaciones y mensajes. No se anuncian búsqueda o reservas como
funcionalidades disponibles. Sin dependencias nuevas ni cambios de persistencia.
**Decisión humana:** mantener por ahora H2 en memoria y no publicar cambios.
**Verificación:** `.\mvnw.cmd clean verify`: BUILD SUCCESS, 9 pruebas sin fallos,
errores ni omitidas. Inicio y registro revisados visualmente en navegador en
escritorio y a 375 px; navegación al formulario comprobada. Instancia temporal
en 8080 detenida después de revisar. Diff comprobado sin errores de espacios.
**Estado:** propuesta local, sin commit, push, PR ni revisión humana final.

## Actualización de estados documentales — 20 de octubre de 2026

**Solicitante y revisión del plan:** Jorge autoriza corregir los estados tras la
auditoría y acepta el plan de cinco documentos, conservando el historial.
**Herramienta:** Codex.
**Alcance:** Plan de Calidad, AI-01, decisiones del registro, Plan de Configuración
y esta entrada. Se añaden fechas y enlaces a #24, #25, #27, #28, #29 y #30.
Se distingue la revisión de documentos ya integrados de la revisión pendiente de
esta actualización. No se cambian código, responsables, fechas planificadas ni
reglas del cliente; demo, versión, Project y dudas reales permanecen pendientes.
**Verificación:** `.\mvnw.cmd clean verify`: BUILD SUCCESS el 20/10/2026,
9 pruebas, 0 fallos, 0 errores y 0 omitidas. Diff revisado sin errores de espacios;
enlaces locales comprobados. No se han cambiado código ni configuración.
**Estado:** cambios locales en `codex/docs-refresh-document-status`; sin aprobación
ni integración automática. La aceptación final de la entrega corresponde al equipo.

## Principios

- La IA puede proponer, pero el equipo decide.
- Todo cambio debe ser comprendido y revisado.
- Las propuestas deben verificarse mediante las herramientas correspondientes.
- No se integrará código generado por IA sin revisión humana.

## Uso de IA para organización y análisis de materiales

Esta actividad de organización no constituye por sí sola el Hito 1 funcional.

**Tarea delegada:** Organización y análisis de las sesiones S1-S3 a partir de los materiales de la asignatura.

**Contexto proporcionado:** Materiales oficiales S1, S2, S3, Proyecto2026 y diagramas del proyecto.

**Herramienta utilizada:** ChatGPT.

**Resultado final:** No consta un resultado específico de esta propuesta inicial. Las actuaciones posteriores se documentan en las entradas siguientes.

**Verificación realizada:** No consta una comprobación específica de esta propuesta inicial; véase el registro posterior de revisión de S1.

**Qué aceptó/modificó/rechazó el equipo:** No consta una decisión colectiva específica de esta propuesta inicial. Se conservan las decisiones humanas documentadas en las sesiones posteriores.

## Revisión de S1 — 14 de octubre de 2026

**Herramienta:** Codex, mediante la cuenta GitHub CLI JorgeMartinSanchez.
**Solicitante:** Jorge Martín Sánchez; no se atribuye revisión a otros integrantes.
**Contexto:** S1, enunciado, capturas de avisos, README, AGENTS, AI_USAGE, issues,
Project y conversación. Se consultaron las fuentes y el estado remoto antes de editar.
**Plan:** conservar lo realizado; resumir encargo;
separar dudas y aclaraciones; concretar criterios de #16; documentar objetivo
provisional y evidencia real. No modificar código ni integrar cambios.
**Decisiones humanas:** Jorge autoriza los ajustes, confirma empresa, correo y
accesos, acepta registro persistente como objetivo provisional e indica no tocar #17.
Durante la ejecución pide mantener el nombre original del Project. Se conserva
ForjaByte Company-Planificacion; el cambio de título inicial se revierte.
**Resultado:** documentación preparada en README y docs/session1-review.md;
aclaraciones añadidas a #15 y criterios añadidos a #16, comprobados en GitHub.
El nombre del Project se restauró y comprobó; #17, estados y responsables se conservaron. Revisión del equipo
y aceptación final pendientes. No se presenta este análisis como hito funcional.
**Verificación:** comparación de documentos y GitHub; `.\mvnw.cmd verify`:
BUILD SUCCESS, 1 prueba sin fallos ni errores. Diff comprobado respetando los
finales de línea existentes. Solo se modifican documentos; no se añade código.
**Valor aportado:** distinguir lo completado, lo provisional y lo pendiente sin
duplicar trabajo ni inventar requisitos o decisiones del cliente.

## Implementación retirada

El 14 de octubre de 2026 Jorge aceptó un plan de registro persistente. Codex lo
implementó localmente y ejecutó verify: 8 pruebas sin fallos. Después Jorge pidió
retirar el trabajo; se eliminaron los archivos nuevos, se restauraron los existentes
y se volvió a main. No hubo commit, push ni PR de esa implementación.
Este registro describe un uso real de IA, no una funcionalidad entregada.

## Plan de Gestión de Configuración — 15 de octubre de 2026

Jorge autoriza a Codex a preparar #20 después de revisar el plan propuesto.
Se comprueban issues, ramas y PR abiertas para no duplicar trabajo visible.
Se crea docs/plan-gestion-configuracion.md y se enlaza desde el README.
Se documenta main sin protección técnica (protected: false); no se cambian
permisos, responsables ni reglas remotas. El contenido se prepara como propuesta
para revisión humana, sin atribuir aceptación a Carlos ni a otros integrantes.
Verificación: `.\mvnw.cmd verify`, BUILD SUCCESS, 1 prueba sin fallos ni errores;
diff comprobado sin errores. Esta actividad documental no
constituye el Hito 1 funcional y el agente no aprueba ni integra la propuesta.


## Hito 1 – Desarrollo funcional
El Hito 1 corresponde al desarrollo del registro persistente de usuarios (#10).
El agente apoyó la implementación de forma incremental y cada paso fue
supervisado y verificado antes de continuar

### Ajuste de configuración JPA/H2 — 15 de octubre de 2026

Jorge autorizó a Codex a quitar la propiedad spring.application.name duplicada,
corregir la sangría de una dependencia y documentar las dependencias JPA/H2,
la conexión de la consola y el carácter temporal de los datos en memoria.
Se mantiene la configuración previa, sin nuevas entidades, formularios ni reglas
de registro. Jorge pide código sencillo y acorde con las técnicas de clase.
La revisión humana sigue pendiente; este ajuste no completa el Hito 1.
Verificación del ajuste: `.\mvnw.cmd verify`, BUILD SUCCESS, 1 prueba sin fallos
ni errores; diff revisado sin errores de espacios (respetando CRLF).

### Primera entidad Usuario — 15 de octubre de 2026

Jorge revisó y aceptó crear únicamente la entidad Usuario en domain con id Long
generado y email, nombre, apellidos y DNI obligatorios; email único. Estos campos
proceden del plan humano provisional de #10, no de respuestas del cliente.
Codex utiliza anotaciones JPA, constructores y métodos de acceso explícitos,
acordes con el nivel y las técnicas de clase. No se añaden repositorios,
formularios ni relaciones entre usuario y propietario. Las columnas no nulas no
sustituyen la validación de cadenas vacías del futuro flujo de registro.
Hibernate genera la tabla usuarios con las cinco columnas y la restricción única
del email durante la prueba de arranque. `.\mvnw.cmd verify` termina en BUILD
SUCCESS: 1 prueba sin fallos ni errores. No se ha probado todavía guardar usuarios.

### Repositorio de usuarios — 15 de octubre de 2026

Jorge aprueba añadir UsuarioRepository y una prueba de guardado y recuperación.
La interfaz extiende JpaRepository<Usuario, Long>, sin consultas personalizadas.
La prueba usa una base H2 en memoria independiente (usuarios_test), guarda con
saveAndFlush y limpia la caché de JPA antes de recuperar por id y comprobar todos
los campos. La transacción del test se revierte al terminar. Los datos de ejemplo
no aparecen en la consola de la aplicación: son datos de prueba, no registros reales.
No se añaden servicio, validaciones de registro, controlador ni formulario.
Verificación: `.\mvnw.cmd verify`, BUILD SUCCESS, 2 pruebas sin fallos ni errores
(arranque y guardado/recuperación). Hibernate ejecutó INSERT y SELECT sobre H2.
Diff revisado sin errores de espacios. Revisión humana e integración pendientes.


### Servicio de usuarios — 15 de octubre de 2026

Jorge aprueba crear UsuarioService, añadir existsByEmail al repositorio y probar
registro válido, campos null/vacíos/espacios y email repetido. El servicio recibe
los cuatro campos, valida antes de guardar y comunica los errores mediante
IllegalArgumentException con mensajes claros. No se incorpora lógica al controlador.
El email se compara tal como se recibe: no se han acordado reglas nuevas de
normalización o formato. La restricción única de BD sigue protegiendo duplicados
concurrentes; su tratamiento web se revisará al preparar el controlador.
Las pruebas usan H2 independiente y transacciones que se revierten al terminar.
No se añaden formularios en este paso. `.\mvnw.cmd verify`: BUILD SUCCESS,
5 pruebas sin fallos ni errores (arranque, repositorio y tres del servicio).
Diff comprobado sin errores de espacios. Revisión humana pendiente.


### Formulario y documentación del Hito 1 — 15 de octubre de 2026

Jorge autoriza continuar con controlador y formulario y solicita estilos.
Se añaden UsuarioController, registro.html, CSS propio y pruebas del flujo web.
La lógica de registro se conserva en el servicio. El controlador muestra errores
sin descartar los datos introducidos y redirige tras el éxito.
La ficha provisional está en [AI-01](docs/ai/AI-01-hito-funcional.md); registra plan,
decisiones conocidas, límites y comprobaciones pendientes. No se inventan reviews.
Verificación: `.\mvnw.cmd verify`, BUILD SUCCESS, 9 pruebas sin fallos ni errores;
revisión visual del formulario en navegador en tamaños estrecho y escritorio.
Instancia de revisión arrancada en 8081, sin modificar el puerto configurado.
Por petición de Jorge se detuvo esa instancia y se arrancó la aplicación en el
puerto original 8080. A partir de este punto se utiliza únicamente 8080.
Cambios locales sin commit ni PR; comprobación manual del equipo pendiente.


### Preparación de la PR del Hito 1 — 15 de octubre de 2026

Jorge autoriza guardar el trabajo, actualizar la rama con main, completar la
instrucción de revisión JPA, decisiones y modelo, y preparar PR en borrador.
Se conserva la documentación previa de S1-S3. Los commits se atribuyen a
JorgeMartinSanchez mediante su correo noreply de GitHub. No se cambia main ni se
aprueba la propuesta. Las notas anteriores describen el estado local en cada
paso; desde este punto el trabajo está guardado en commits para preparar su push.
La prueba manual y la consulta de datos del usuario siguen pendientes de confirmar.
Verificación tras actualizar la rama: `.\mvnw.cmd verify`, BUILD SUCCESS,
9 pruebas sin fallos ni errores. Diff revisado, sin errores de espacios.


## Verificación y revisión de la PR #25 (Hito 1) — 17 de octubre de 2026

**Responsable:** Carlos Ramos Cabañas.

**Herramienta:** Claude, como asistente, con acceso de solo lectura a mi copia local del repositorio. No modificó archivos ni ejecutó comandos en el repositorio.

**En qué ayudó:** explicar los pasos de verificación de S4 y los comandos de Git necesarios.

**Qué hice yo:** ejecuté `.\mvnw.cmd clean verify` (9 pruebas, 0 fallos), probé el formulario (alta correcta, email repetido y campos vacíos o con espacios), comprobé los datos en la consola H2 y revisé `git status` y `git diff`. Aprobé la PR #25 y realicé el merge.

**Propuesta descartada:** la IA sugirió añadir un listado de usuarios dentro de la PR #25. Lo descarté antes de subirlo porque modificaba la PR de otro compañero sin su acuerdo. Pero me pareció buena idea para hablarla con los compañeros.

**Verificación:** resultados obtenidos por mí en local. La IA comprobó en mi copia que no quedaba ningún cambio sin subir y que el merge coincidía con la rama revisada.

## Plan de Calidad inicial (#26)  17 de octubre de 2026

**Responsable:** Carlos Ramos Cabañas.

**Herramienta:** Claude, como asistente.

**Qué hice yo:** elegí la tarea, creé la issue #26 y la rama, y aporté la información base: los resultados de mi verificación del registro y las limitaciones que detecté al probarlo, como el uso del DNI como dato personal. Revisé el contenido y decidí qué problemas, deuda y acciones mantener.

**En qué ayudó la IA:** estructurar y redactar bien el plan a partir de la plantilla de S5, la PR #25 y la información de mi verificación. Además, me dio alguna idea que añadí mientras le explicaba mis ideas o lo que quería poner.

**Qué modifiqué:** completé la identificación con la iteración actual del Project (Iteration 3).

**Verificación:** `.\mvnw.cmd clean verify` → BUILD SUCCESS; revisión del diff; revisión de otra persona en la PR.

**Valor aportado:** me ayudó a ordenar la información en la estructura de la plantilla y a plantear algunas decisiones que yo no había considerado.
## Actualizacion documental de AI-01  19 de octubre de 2026

Jorge autoriza adaptar la ficha a la plantilla oficial que aporta en la raíz del
repositorio. Codex actualiza solo docs/ai/AI-01-hito-funcional.md y esta referencia,
conservando el resto de entradas y el trabajo pendiente de los compañeros.
Se incorporan las evidencias de #10 y #25, la aprobación de Carlos y la integración
del 17/10, diferenciándolas de su declaración de pruebas en la PR #27 aún abierta.
Jorge confirma el 19/10 que probó alta, email repetido y consulta H2 con éxito;
no se inventan datos de prueba exactos, capturas ni decisiones individuales.
La ficha distingue pruebas del agente, confirmaciones humanas y límites conocidos.
No se modifica código ni se aprueba o integra esta documentación automáticamente.
Verificación: `.\mvnw.cmd verify`, BUILD SUCCESS, 9 pruebas sin fallos ni errores.
Se comprobaron las diez secciones de la plantilla, los enlaces locales y el diff.
La actualización se presenta en PR en borrador para revisión humana; no cierra
por sí sola #16 ni las tareas de otros integrantes.


## Registro de propietarios (#11)  26 de octubre de 2026

**Responsable:** Carlos Ramos Cabañas.

**Herramienta:** Claude, como asistente, con acceso de solo lectura al repositorio en GitHub. No subió cambios, ni tiene permisos para ello.

**En qué ayudó la IA:** revisar las dependencias de las issues abiertas para elegir #11, ordenar los pasos del trabajo y plantear dos formas de modelar al propietario: una clase aparte o un rol dentro de `Usuario`. Le pregunte cual iria mejor y recomendó el rol. También me ayudó con los códigos, ayudandome a entender el código que no llegaba a comprender y que ya habia, ha encontrar los errores que cometia dentro de mis lineas y así guiandome hasta hacer el codigo como Claude creía correcto; pruebas, diciendome como probar y verificar que todo va bien; y documentación, ayudandome en este último a redactarlo mejor.

**Sobre el uso de la IA en el código:** Mi método de uso de la IA en el código es ir haciendo parte por parte conjuntamente con Claude, entendiendo cada punto; y cuando acababa de poner esa parte bien la añadia al codigo en visual.

**Qué hice yo:** decidí hacer #11 y lo comuniqué en #34. Acepté el rol como decisión provisional, apliqué y revisé los cambios en mi rama, ejecuté las pruebas y probé el formulario y la consola H2. Además de escribir y revisar el código.

**Verificación:** `.\mvnw.cmd clean verify` → BUILD SUCCESS, 39 pruebas; prueba manual de los dos registros y `SELECT * FROM USUARIOS;` con los roles correctos.

**Pendiente:** contrastar la decisión con el diagrama de clases del cliente y con la respuesta de #15.

## Inicio de sesión (#12)  1 de noviembre de 2026

**Responsable:** Carlos Ramos Cabañas.

**Herramienta:** Claude, como asistente, con acceso de solo lectura al repositorio en GitHub. No subió cambios, ni tiene permisos para ello.

**En qué ayudó la IA:** explicarme cómo encadenar esta PR a la de #11 (#39), que todavía estaba en revisión, para no mezclar las dos issues. Plantear tres formas de guardar las contraseñas (Spring Security completo, solo `spring-security-crypto` o cifrar a mano) y recomendar la segunda. También me ayudó con los códigos, ayudandome a entender el código que no llegaba a comprender y que ya habia, ha encontrar los errores que cometia dentro de mis lineas y así guiandome hasta hacer el codigo como Claude creía correcto; pruebas, diciendome como probar y verificar que todo va bien; y documentación, ayudandome en este último a redactarlo mejor. Sigo utilizando el mismo modus operandi al escribir el codigo y aprender sobre ello

**Qué hice yo:** decidí hacer #12 sobre #11 y avisé al equipo. Acepté BCrypt y el email como credencial de forma provisional, apliqué y revisé los cambios en mi rama, ejecuté las pruebas y probé el registro con contraseña, el inicio de sesión correcto y los errores. Además de escribir y revisar el código.

**Verificación:** `.\mvnw.cmd clean verify` → BUILD SUCCESS, 55 pruebas; prueba manual del inicio de sesión y `SELECT * FROM USUARIOS;` con la contraseña guardada cifrada.

**Pendiente:** respuesta del cliente sobre las credenciales (#15) y valorar Spring Security completo cuando haya rutas que proteger.

## Plan de Pruebas (#41)  6 de diciembre de 2026

**Responsable:** Carlos Ramos Cabañas.

**Herramienta:** Claude, como asistente. Leyó el repositorio en GitHub; no subió cambios, ni tiene permisos.

**En qué ayudó la IA:** Me guio paso a paso por la S6: leer el error del primer `clean verify` (faltaba `UsuarioRepository.class` en `target`), mejorar `rechazarCadaCampoObligatorioVacio` para que compruebe el mensaje, proponer el defecto deliberado (`isBlank` por `isEmpty`), añadir al plan los casos de #11 y #12, detectar otras pruebas que solo comprueban el tipo de excepción. Al principio dijo que la prueba antigua no habría detectado el defecto; al revisarlo lo corrigió (sí lo detectaba, pero más tarde y sin decir por qué) y así queda en el §8.

**Qué hice yo:** comprobé de dónde salía cada caso del plan, apliqué la mejora de la prueba, introduje el defecto y lo quité, ejecuté las pruebas y guardé las capturas. Revisé el TEST_PLAN, el README y el Plan de Calidad antes de cada commit.

**Verificación:** `.\mvnw.cmd test "-Dtest=UsuarioServiceTests#rechazarCadaCampoObligatorioVacio"` en verde, en rojo con el defecto y en verde otra vez; `.\mvnw.cmd clean verify` → BUILD SUCCESS, 55 pruebas.

**Pendiente:** el resto de pruebas débiles del §7 del TEST_PLAN; el Hito 2 (AI-02) y la skill S6 en otra issue.

## Hito 2, parte S6 (#43) — 8 de diciembre de 2026

**Participante humano confirmado:** Jorge Martín Sánchez. Se mantiene la
asignación de #43 a Carlos; no se atribuye a otros integrantes esta revisión.

**Herramienta:** Codex, con acceso al código, #43, TEST_PLAN y skill S6 de la rama
`test/43-hito2-pruebas-ia`. No se aprueban ni integran PR.

**Asistencia:** Codex propuso el mínimo de contraseña (CP-32) con 7, 8 y 9;
Jorge aceptó ese diseño asistido. Después Codex propuso código para 7, señaló que
faltaban 8 y 9, y Jorge aceptó ampliarlo. Codex escribió las tres pruebas,
ejecutó las comprobaciones y redactó la ficha AI-02 y esta entrada. No se afirma
que el diseño o la detección de la carencia fueran exclusivamente humanos.

**Verificación real:** 3 pruebas nuevas verdes; defecto temporal `< 7` en lugar
de `< 8`: 1 prueba roja por ausencia de la excepción esperada; servicio
restaurado; `.\mvnw.cmd clean verify`: BUILD SUCCESS, 58 pruebas, sin fallos,
errores u omitidas. Producción sin diferencias. Logs en tmp, no versionados.

**Estado antes de S7:** preparado localmente para revisión, con JaCoCo e integración pendientes.
Detalle: [AI-02](docs/ai/AI-02-hito-pruebas-verificacion.md).

## Hito 2, parte S7 (#43) — 9 de diciembre de 2026

**Participante humano confirmado:** Alejandro.

**Herramienta:** ChatGPT, como asistente para la verificación
del software en la rama `test/43-hito2-pruebas-ia`.

**Asistencia:** ChatGPT proporcionó instrucciones para configurar
JaCoCo, interpretar los informes de cobertura y detectar una
condición sin cubrir en el método iniciarSesion. Propuso la
prueba CP-33 y ayudó a actualizar TEST_PLAN, AGENTS.md y AI-02.

**Intervención humana:** Alejandro aplicó los cambios manualmente
en VS Code, ejecutó los comandos de Maven, comprobó los resultados
y realizó los commits. La skill S7 se añadió después del análisis
inicial de cobertura.

**Verificación real:** 58 pruebas correctas inicialmente.
Tras añadir CP-33, se ejecutó `.\mvnw.cmd clean verify`
con BUILD SUCCESS, 59 pruebas, 0 fallos, 0 errores y 0 omitidas.

**Cobertura:** 96 % de instrucciones. La cobertura de ramas
aumentó del 98 % al 100 %. Esto no garantiza la ausencia
de defectos.

**Estado previo al merge:** S7 verificada localmente y revisada por un compañero.

**Evidencias:** [Capturas finales de Maven y JaCoCo en la PR #44](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/44#issuecomment-7561613637).

### 12/12/2026 · Cierre documental del Hito 2

El 09/12/2026 se integraron en `main` el plan inicial y las pruebas de #41 mediante la [PR #42](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/42) (`e71ed9b`) y la ampliación de #43 con JaCoCo mediante la [PR #44](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/44) (`edb89fe`).

A petición de Jorge, Codex contrastó el historial con AI-02 y el plan de pruebas, actualizó los estados y comprobó los informes de Maven y JaCoCo de la versión integrada. El 14/12, tras la revisión de Carlos en #48, Codex corrigió el §9, unificó la referencia a la ejecución del 12/12 y distinguió la verificación posterior a #47.

## Cierre de S8 (#45) y revisión de PR  12 de diciembre de 2026

**Responsable:** Carlos Ramos Cabañas.

**Herramienta:** Claude, como asistente. Leyó el repositorio público para saber los cambios de mis compañeros y los que faltaba; y las capturas de Sonar de la #45 y la #49; no subió cambios, ni tiene permisos. No pudo ejecutar Maven, así que todas las ejecuciones son mias.

**En qué ayudó la IA:** usé Claude como apoyo. En la #45 me ayudó a relacionar los mensajes de las capturas de Sonar con sus reglas, me propuso una decisión para cada incidencia del §9.6 del Plan de Calidad y me ayudó a unir la versión de Diego con la de `main` (#49). Para el §10.4 del TEST_PLAN me indicó, a partir del código, a qué corresponden las 10 líneas sin cubrir.

**Qué hice yo:** la decisión final de cada incidencia del §9.6 y de las pruebas que quedan pendientes en el TEST_PLAN es mía. Revisé la #48 y pedí cambios (§9 del TEST_PLAN y rama documental), y probé la #49 en su rama antes de aprobarla e integrarla. Acordé con Diego terminar la #45, hice el merge de `main` en su rama, ejecuté las pruebas, comprobé en el informe de JaCoCo que las líneas sin cubrir por paquete (6, 2 y 2) coinciden con el §10.4 y revisé los documentos antes de cada commit. No se ha cambiado código ni pruebas.

**Verificación:** `.\mvnw.cmd clean verify` → BUILD SUCCESS, 59 pruebas, 0 fallos, 0 errores y 0 omitidas; JaCoCo: 23 de 612 instrucciones, 0 de 56 ramas y 10 líneas sin cubrir. En este cierre no se ha lanzado `sonar:sonar`.

**Pendiente:** que otro integrante revise la #45; revisar la #47 (Hito 3); las incidencias aceptadas del §9.6 y las pruebas pendientes del §7 del TEST_PLAN.

## Sesión S10 — Auditoría final (13/12/2026)

**Participante humano:** Alejandro Jiménez García-Oliva.

**Herramienta:** ChatGPT, con acceso de lectura al
repositorio mediante GitHub.

**Rama de trabajo:** `docs/auditoria-final-s10`.

**Asistencia:** ChatGPT ayudó a revisar el estado del
repositorio, planificar la auditoría, interpretar los
resultados y redactar la documentación.

**Intervención humana:** Alejandro realizó manualmente
el clonado, la ejecución de Maven, las comprobaciones
funcionales desde el navegador, la consulta de SonarQube,
la edición de documentos y los commits.

**Verificación real:**

- Auditoría desde una copia limpia del repositorio.
- Commit auditado: ffe1a8a.
- Java 17.0.12 y Maven 3.9.16.
- BUILD SUCCESS.
- 59 pruebas, sin fallos, errores ni omisiones.
- JaCoCo: 96 % de instrucciones y 100 % de ramas.
- Registro de usuarios, propietarios e inicio de sesión
  comprobados manualmente.
- Consulta del análisis existente de SonarQube:
  cobertura del 94,9 % y Quality Gate FAILED.
- Revisión documental de los tres hitos.

**Decisiones:** No modificar el código de producción,
las pruebas ni las reglas de Sonar. Conservar la deuda
técnica identificada y respetar las PR de los compañeros.

**Estado:** Auditoría individual realizada, pendiente
de revisión e integración. Retrospectiva y versión
definitiva pendientes de coordinación con el equipo.

**Documentación:** [Auditoría final S10](docs/auditoria-final-s10.md).
## Regresión del Hito 3 (#46) y revisión de PR  14 de diciembre de 2026

**Responsable:** Carlos Ramos Cabañas.

**Herramienta:** Claude, como apoyo. Leyó el repositorio público; no subió cambios ni podía ejecutar Maven.

**En qué ayudó la IA:** usé Claude como apoyo. Me ayudó a localizar en el diff de `68d17da` qué pruebas cubren el riesgo del país emisor y me propuso un defecto deliberado para comprobarlo. También me ayudó a redactar la actualización del TEST_PLAN, la evidencia de no regresión de la AI-03 y los comentarios de revisión de la #48, la #50, la #51 y la #52.

**Qué hice yo:** la regresión del Hito 3 la hice yo: ejecuté las pruebas en mi equipo, metí el defecto deliberado, comprobé que fallaban las tres pruebas y restauré el código. Revisé el diff de `68d17da`, aprobé e integré la #48 y revisé el TEST_PLAN antes del commit. La decisión de qué se documenta y qué queda pendiente es mía. No se ha cambiado código ni pruebas.

**Verificación:** con el defecto deliberado fallaron las 3 pruebas elegidas y, al restaurar el código, volvieron a pasar; `.\mvnw.cmd clean verify` → BUILD SUCCESS, 59 pruebas, 0 fallos, 0 errores y 0 omitidas.

**Pendiente:** las pruebas débiles del §7 y la prueba del error de integridad de propietarios.

## Sesión S10 - Correcciones de la auditoría (14/12/2026)

- Responsable: Alejandro Jiménez García-Oliva.
- Herramienta utilizada: ChatGPT.
- Objetivo: atender las observaciones de Jorge y Carlos
  en la revisión de la PR #51.

### Uso de la IA

- Ayuda para resolver el conflicto al actualizar la rama.
- Propuesta de comandos para comprobar archivos
  temporales y posibles credenciales.
- Revisión del estado de las PR y de los planes
  de pruebas y calidad.
- Apoyo en la actualización de la auditoría y del README.

### Supervisión humana

Alejandro ha ejecutado los comandos, comprobado sus
resultados, incorporado los cambios y realizado los commits.

### Resultado y limitaciones

Se han atendido las observaciones documentales de
ambos revisores. No se ha modificado el código fuente
ni se han ejecutado nuevas pruebas o análisis de SonarQube.

La verificación de la versión definitiva de entrega
continúa pendiente.

## Sesión S10 - Cierre documental y auditoría (15/12/2026)

**Responsable:** Alejandro Jiménez García-Oliva.

**Herramienta:** ChatGPT, con acceso de lectura al repositorio GitHub.

**Objetivo:** actualizar la auditoría final, revisar los tres hitos
agénticos y completar la documentación correspondiente a la #58.

**Asistencia de IA:** revisión del estado de las PR, consulta de las
evidencias de los hitos, propuesta de comandos de verificación,
interpretación de JaCoCo y redacción de las actualizaciones documentales.

**Intervención humana:** Alejandro ha autorizado el plan, clonado el
repositorio, creado la rama, ejecutado Maven, generado las capturas,
aplicado los cambios documentales y realizado los commits.

**Verificación real:** commit 5e25769, 150 pruebas correctas,
0 fallos, 0 errores y 0 omitidas. BUILD SUCCESS en 49,611 segundos.
JaCoCo: 98 % de instrucciones, 96 % de ramas y 97,23 % de líneas.

**Decisiones:** conservar los resultados históricos, no modificar
código ni pruebas y no atribuir aprobaciones humanas inexistentes.
Dejar el análisis definitivo de SonarQube a su responsable.

### Seguimiento de las integraciones

Las referencias a integraciones pendientes de las entradas anteriores
corresponden al momento en que fueron redactadas.

A fecha de la revisión del 15/12/2026 están integradas las PR
#48, #50, #51, #52, #53 y #56, así como las funcionalidades
incorporadas mediante #54, #66, #67, #68, #69, #70, #71, #72,
#73 y #74.

Las PR #75, #76 y #77 permanecen abiertas en el momento de la
comprobación. Las 153 pruebas de #76 todavía corresponden a su rama.

**Limitaciones:** no se ha ejecutado un nuevo análisis de SonarQube.
Queda pendiente la verificación de la versión definitiva después
de integrar todas las aportaciones del equipo.


## 14/12/2026 · Jorge Martín Sánchez · Codex · Publicar alojamientos (#5)

Jorge eligió incluir título, ubicación, tipo, modalidad de reserva, precio por noche y descripción. Los campos y límites de esta primera versión son decisiones de diseño pendientes de revisión del equipo.

Codex preparó el cierre de sesión, la publicación por propietarios, el listado público, las pruebas y la documentación. La identidad procede de la sesión y el servicio consulta el rol en H2. Se descartó ampliar este cambio a la gestión de reservas.

Verificación por Codex con `.\mvnw.cmd clean verify` en la rama de trabajo. Pasaron 73 pruebas, incluidas 14 nuevas, sin errores ni omisiones. JaCoCo registró 61 de 61 líneas cubiertas entre Propiedad, PropiedadService y PropiedadController. Pendientes la revisión humana, la comprobación visual y el análisis Sonar de la versión que se vaya a entregar.

### 15/12/2026 · Revisión de la PR #54 · Jorge Martín Sánchez

Carlos detectó un 404 al registrar la primera cuenta y Diego contrastó el ajuste de cookies. El equipo compartió la configuración en la carpeta 1 del ZIP generado con Claude. Codex reprodujo el fallo en `0f84b5a` con ambos roles, aplicó el ajuste, conservó la documentación de main y añadió pruebas independientes del precio con coma y del cierre de sesión.

Con `.\mvnw.cmd clean verify` pasaron 75 pruebas, sin fallos, errores ni omisiones. MockMvc no reproducía la reescritura de URLs. Codex comprobó el JAR con clientes HTTP nuevos y cookies habilitadas. Ambos registros redirigieron a la portada sin `;jsessionid`, la confirmación desapareció al recargar y se pudo iniciar y cerrar sesión. Queda la revisión humana.

### Seguimiento de la PR #54 · Registro de usuarios y propietarios

Jorge pidió volver al inicio tras crear una cuenta y aceptó ofrecer el acceso a la sesión en esa primera visita. Codex ajustó las redirecciones de ambos registros y las vistas, manteniendo el formulario ante errores. Se ampliaron las comprobaciones de CP-02 y CP-20 con la misma sesión de MockMvc para verificar la confirmación, su desaparición al recargar y la existencia de una única cuenta. La nueva ejecución de `.\mvnw.cmd clean verify` superó las 73 pruebas sin fallos, errores ni omisiones.

## 14/12/2026 · Jorge Martín Sánchez · Codex · Consulta de inmuebles (#14)

Jorge eligió preparar una rama separada sobre la #54. Codex añadió enlaces desde el catálogo, consulta por identificador y una ficha pública sin datos personales del propietario. El cambio aprovecha el repositorio JPA existente. Quedan fuera las fotos, la búsqueda por fechas y las reservas.

Codex ejecutó `.\mvnw.cmd clean verify` en una copia aislada de la rama. Las 76 pruebas pasaron, incluidas tres nuevas para el listado vacío, la consulta entre dos anuncios y el identificador inexistente. La revisión humana y la verificación de la versión final siguen pendientes.

**15/12/2026.** Al sincronizar la #55 con la #54 (`287fd8b`), Codex repitió la verificación en una copia limpia con 78 pruebas superadas. En otra copia temporal probó el conjunto de funcionalidades del ZIP generado con Claude, manteniendo las cookies de la #54. Pasaron 127 pruebas. Esta última cifra corresponde al ensayo del ZIP y queda fuera del alcance de la #55.

## 15/12/2026 — Diego — Guardar reservas (#59)

**Uso de IA:** se ha utilizado el código base del ZIP compartido por el equipo, generado con Claude, y ChatGPT como apoyo para revisar su integración y los requisitos.

**Cambios realizados:**
- Creación de la entidad Reserva.
- Creación de ReservaRepository.
- Incorporación de cinco pruebas de persistencia y disponibilidad.

**Verificación humana:** Diego ha incorporado los archivos y ejecutado `.\mvnw.cmd clean verify`. Resultado: 83 pruebas correctas, 0 fallos, 0 errores y 0 omitidas. BUILD SUCCESS.

**Pendiente:** revisión por otro integrante e integración en main.

## 15/12/2026 — Diego — Reservar alojamiento (#60)

**Uso de IA:** código base del ZIP compartido por el equipo, generado con Claude, y asistencia de ChatGPT durante la integración.

**Cambios realizados:**
- Servicio y controlador de reservas.
- Selección y validación de fechas.
- Comprobación de disponibilidad.
- Cálculo de noches y precio total.
- Gestión del estado inicial de la reserva.
- Incorporación de 14 pruebas automatizadas.

**Verificación humana:** ejecución de `.\mvnw.cmd clean verify`, con 97 pruebas correctas, 0 fallos, 0 errores y 0 omitidas. BUILD SUCCESS. Comprobación funcional desde el navegador.

**Dependencia:** issue #59, correspondiente a la persistencia de reservas.

Pendiente de revisión humana e integración.


## 15/12/2026 · Jorge Martín Sánchez · Pago simulado (#63)

Claude generó la propuesta de código y pruebas compartida por el equipo en la carpeta 6. Jorge pidió preparar la #63 en una copia local separada. Codex revisó el flujo de pago y devolución, comprobó la referencia tras recuperar el pago de H2 y añadió una prueba del selector de métodos y del aviso de simulación.

Codex adaptó el pago a main (cd3bd84) conservando las pruebas de reservas y solicitudes del equipo. Tras corregir los argumentos de pago en las pruebas, .\mvnw.cmd -o clean verify ejecutó 115 pruebas sin fallos, errores ni omisiones. Pendiente de revisión humana.

## 15/12/2026 · Jorge Martín Sánchez · Lista de deseos (#64)

Claude generó la propuesta de la carpeta 7 del ZIP del equipo. Codex adaptó la ficha, los estilos y el enlace de inicio sobre la rama de pagos. Reforzó la prueba de aislamiento para comprobar que el primer inquilino sí ve el anuncio y que ambas consultas responden con HTTP 200.

Con Java 17 y .\mvnw.cmd -o clean verify pasaron 120 pruebas sin fallos, errores ni omisiones. Codex probó por HTTP el guardado repetido y la retirada del anuncio, la confirmación, el rechazo y la devolución simulada con sesiones independientes y H2 temporal. Pendiente de revisión humana.

## 15/12/2026 — Alejandro Jiménez García-Oliva — Mis reservas (#62)

**Uso de IA:** código base del ZIP compartido por el equipo, generado con Claude, y asistencia de ChatGPT para adaptar la funcionalidad, preparar código y pruebas y documentar los resultados.

**Cambios realizados:**
- Consulta de las reservas del inquilino identificado.
- Pantalla de Mis reservas con fechas, alojamiento, precio total y estado.
- Enlaces desde la portada y la ficha del alojamiento.
- Diferenciación visual de los estados.
- Incorporación de tres pruebas automatizadas.

**Verificación humana:** ejecución de `.\mvnw.cmd clean verify`, con 100 pruebas correctas, 0 fallos, 0 errores y 0 omitidas. BUILD SUCCESS. Comprobación manual desde el navegador con un inquilino sin reservas y posteriormente con una reserva confirmada de 150 euros.

**Dependencias:** issues #59 y #60. Se ha adaptado la implementación para no depender de la issue #61.

**Limitaciones:** los estados pendiente y rechazada se han comprobado mediante pruebas automatizadas. No se ha ejecutado un nuevo análisis de SonarQube.

Pendiente de revisión por otro integrante e integración en main.

## 15/12/2026 — Carlos — Confirmar o rechazar solicitudes (#61)

**Uso de IA:** Claude como apoyo. Me propuso varias formas de hacerlo y hicimos juntos el código, luego lo ejecute para revisar que todo habia quedado bien.

**Qué decidí yo:** que las solicitudes salieran en una tabla para compararlas, en vez de en tarjetas, por lo que vimos en IPO de no cargar la memoria.

**Cambios realizados:**
- Pantalla de solicitudes pendientes, con la que entra antes primero y un aviso si faltan 3 días o menos.
- Confirmar y rechazar, solo para el dueño del alojamiento.
- Nueve pruebas nuevas.

**Error encontrado al probarlo:** en una ventana estrecha la tabla no cabía y los botones Confirmar y Rechazar se quedaban fuera, a la derecha. Las pruebas no lo detectaban porque miran el contenido de la página, no cómo se ve. Se arregló en `solicitudes.css`, juntando las columnas cuando la ventana es pequeña.

**Verificación humana:** he pasado `.\mvnw.cmd clean verify` con 109 pruebas correctas, 0 fallos y BUILD SUCCESS. En el navegador envié dos solicitudes y comprobé el orden, las noches, el total y el aviso.

**Comprobado después:** en el navegador, los dos botones se ven sin mover la barra, y confirmar y rechazar funcionan.

## 15/12/2026 — Carlos — Errores junto al campo (#65)

**Uso de IA:** Claude como apoyo. Me propuso varias formas de hacerlo y hicimos juntos el código, luego lo ejecute para revisar que todo habia quedado bien.

**Qué decidí yo:** que salieran todos los errores a la vez y no solo el primero, cada uno debajo de su campo, como pusimos en el trabajo de IPO.

**Cambios realizados:**
- El registro apunta todos los errores y los devuelve juntos, en vez de pararse en el primero.
- El campo que está mal sale con borde rojo y su mensaje debajo.
- Cuatro pruebas nuevas.

**Verificación humana:** he pasado `.\mvnw.cmd clean verify` con 113 pruebas correctas, 0 fallos y BUILD SUCCESS. En el navegador puse un email repetido y un DNI incorrecto: salieron los dos errores a la vez y se conservó lo escrito, menos la contraseña.

**Nota de cierre:** la referencia a los dos botones corresponde a la #61, cuya comprobación posterior ya está documentada. La comprobación manual de la #65 figura en esta misma entrada.

## 15/12/2026 — Alberto — Buscar alojamientos (#4)

**Herramienta:** Claude (Claude Code), con acceso al repositorio. No pudo ejecutar Maven en su entorno porque Maven Central estaba bloqueado.

**En qué ayudó la IA:** leyó la issue, el código de `main` (#5, #14, #59 y #60) y propuso el plan. Programó la búsqueda en `PropiedadService`, `PropiedadRepository`, `HomeController` y la portada, y las 26 pruebas nuevas. También redactó este registro, el apartado del TEST_PLAN y el del README.

**Decisiones humanas:** Alberto aprobó el plan y estas decisiones: reutilizar las reglas de fechas y la comprobación de ocupación de la reserva (#60) en lugar de duplicarlas; no crear periodos de disponibilidad porque ninguna issue los define, y dejarlo como limitación; y entregarlo en una sola PR.

**Revisión:** al revisar, se detectó que el desplegable usaba los textos «Vivienda completa» y «Habitación individual». Con ellos, una prueba existente de `PropiedadControllerTests` habría pasado siempre. Se cambiaron por «Viviendas» y «Habitaciones». La primera propuesta de defecto deliberado, renombrar el método del repositorio, no compilaba porque `ReservaRepositoryTests` lo usa por su nombre. Se sustituyó por desplazar las fechas en `estaLibre`.

**Verificación:** 15/12/2026, en el equipo de Alberto: `.\mvnw.cmd clean verify` con 126 pruebas, 0 fallos, 0 errores, BUILD SUCCESS en 25,5 s. Con el defecto deliberado del TEST_PLAN fallan las 3 pruebas de límite (2 fallos y 1 error); restaurado el código, 126 en verde. Tras integrar `main` con #61: 135 pruebas, 0 fallos, BUILD SUCCESS en 25,2 s. Tras la revisión de Jorge (cambios solicitados en #72): pruebas adaptadas al pago de #63, README actualizado y `main` integrada con #63, #64 y #65; 150 pruebas, 0 fallos, BUILD SUCCESS en 36,9 s.

**Pendiente:** revisión de otro integrante e integración.

## 15/12/2026 — Diego López Barriocanal — Documentación final (#58)

Intervención humana: Diego ha incorporado los documentos, ejecutado las pruebas, realizado los commits y creado la PR #77.

Uso de IA: ChatGPT como apoyo para revisar el código existente, actualizar la documentación y comprobar su coherencia con las funcionalidades implementadas.

Cambios realizados:

- Actualización del README.
- Actualización del Plan de Gestión de Configuración.
- Elaboración de los diagramas de entidades y reservas.
- Documentación de las decisiones técnicas.
- Actualización de los enlaces entre documentos.
- Corrección de la documentación del cierre de sesión tras la revisión de Carlos.

Verificación: ejecución de ".\mvnw.cmd clean verify" con 150 pruebas correctas, 0 fallos, 0 errores y 0 omitidas. BUILD SUCCESS. JaCoCo ha analizado 17 clases.

Limitaciones: no se ha modificado código Java ni se ha realizado un nuevo análisis de SonarQube.

Pendiente: revisión humana e integración de la PR #77.

## 15/12/2026 — Alberto — Planificación y dependencias (#34)

**Herramienta:** Claude (Claude Code), con acceso al repositorio y al GitHub Project.

**En qué ayudó la IA:** revisó el Project, las issues y las PR integradas; redactó `docs/planificacion.md` con las iteraciones, el grafo de dependencias, la separación de las dudas de la #15 y el siguiente incremento; y puso al día el Project (iteraciones 6 y 7, estados y responsables).

**Decisiones humanas:** Alberto aprobó el enfoque y estas decisiones: tomar el Project como fuente válida para la discrepancia de la Iteration 3, no cerrar la #15 por falta de respuestas del cliente y no tocar el QUALITY_PLAN para no chocar con la actualización de calidad.

**Revisión:** Carlos revisó la PR #75 y pidió tres correcciones del grafo y los desfases (sentido de la flecha #61→#63, dependencia de la #4 respecto a la #60 y desfases de #5, #14 y #4), verificadas en el código y aplicadas.

**Verificación:** cambios solo de documentación; las cifras y dependencias se contrastaron con las PR y el historial de `git`.
## 15/12/2026 — Carlos — Pruebas débiles del Plan de Pruebas (#57)

**Uso de IA:** Claude preparó los cambios a partir de la lista de pruebas débiles que ya teníamos en el §7 del TEST_PLAN. Yo los monté en el proyecto y los ejecuté.

**Cambios realizados:**
- Corregidas las nueve pruebas pendientes. Dos se han dividido porque comprobaban dos cosas.
- Una prueba nueva: el error de la base de datos al registrar un propietario.
- No se ha tocado el código de la web.

**Verificación humana:** cambié a propósito el límite de la contraseña de 72 a 73. La prueba de antes no lo detectaba y la corregida sí. Después restauré el código y pasé `.\mvnw.cmd clean verify` con 153 pruebas correctas, 0 fallos y BUILD SUCCESS.

## 16/12/2026 — Alejandro — Sincronización de la PR #77

ChatGPT ha asistido en la revisión y resolución del conflicto de AI_USAGE. Alejandro ha incorporado main a la rama de Diego, conservando las aportaciones de todos los integrantes y el enlace a la planificación.

Verificación humana: `.\mvnw.cmd clean verify`, 153 pruebas correctas, 0 fallos, 0 errores y 0 omitidas. BUILD SUCCESS en 46,099 segundos.

No se ha modificado código de producción ni se ha ejecutado un nuevo análisis de SonarQube. La revisión e integración definitiva corresponde al equipo.

## 15/12/2026 · Jorge Martín Sánchez · Codex · Calidad S10

Jorge pidió conservar el análisis inicial y abordar la calidad de producción en una rama separada, dejando la #57 a su responsable. Codex registró las métricas de Sonar, separó la validación del correo, agrupó los datos del documento, extrajo constantes y concretó las importaciones. Se mantuvo @Controller para conservar Thymeleaf y se usó ResponseEntity solo para los errores de autorización. Se adaptaron los datos de dos clases de pruebas de repositorio al constructor de Usuario sin cambiar sus aserciones.

Codex ejecutó las 163 pruebas en local y comprobó los flujos por HTTP. [Resultados y límites de la verificación](docs/quality/evidencias/sonar-s10-5e25769/README.md). Pendientes la revisión humana y la nueva medición en Sonar.

## 16/12/2026 · Jorge Martín Sánchez · Codex · Sincronización de calidad S10

Codex adaptó el formato, documentó los paquetes, añadió mensajes a las aserciones y ajustó la validación y el manejo de errores. Tras incorporar main en la rama de calidad, conservó las entradas del equipo y las dos clases de pruebas de la #76. Actualizó las referencias de §6 del TEST_PLAN y distinguió los análisis históricos de Sonar de la verificación conjunta.

Verificación automatizada en copia aislada de las fuentes de `8c69ea9`: 166 pruebas correctas. [Resultados y limitaciones](docs/quality/QUALITY_PLAN.md). Quedan pendientes la revisión humana del conjunto, la integración y la medición de la versión final.

## 16/12/2026 — Carlos — Revisión de la PR #79

**Uso de IA:** Claude comparó el código de la #79 con el de `main` en una copia de prueba: separó el formato de los cambios de comportamiento, comparó las dos validaciones del correo con casos generados y repitió el mismo recorrido por la web con las dos versiones. No encontró diferencias. También redactó los cambios de documentación.

**Cambios realizados:** estado de las pruebas débiles y del cierre de sesión en el QUALITY_PLAN, acuerdo 3 de la retrospectiva.

**Verificación humana:** pasé `.\mvnw.cmd clean verify` en la rama, con 166 pruebas correctas, 0 fallos y BUILD SUCCESS.

## 16/12/2026 — Carlos — Entrada, página principal y menú (#80)

**Uso de IA:** al probar la web me di cuenta de varias cosas que costaba usar. Decidí que lo primero fuera iniciar sesión, eligiendo inquilino o propietario, y que la página principal fuera para ver viviendas. Claude hizo los bocetos y preparó el código. Yo aprobé los bocetos y revisé el codigo, elegí qué pasa si el rol no es el de la cuenta, lo monté en el proyecto y lo probé en el navegador.

**Cambios realizados:**
- `/` muestra iniciar sesión si no has entrado. Los alojamientos están en `/alojamientos` y se ven sin cuenta.
- Al entrar se elige el rol y se avisa si no es el de la cuenta.
- Menú según el rol, búsqueda que baja a los resultados y diseño nuevo.
- Tras la revisión de la PR: enlace «Alojamientos» en el menú, para que también se marque en la página principal y en la ficha.

**Verificación humana:** `.\mvnw.cmd clean verify` con 176 pruebas correctas, 0 fallos y BUILD SUCCESS, y revisión en el navegador como visitante, inquilino y propietario.

## 16/12/2026 · Jorge Martín Sánchez · Cierre S10

Codex revisó la navegación de la #81, contrastó la cabecera compartida de Thymeleaf y comprobó 12 combinaciones de ruta y rol mediante un DOM simulado. Tras la integración por el equipo, ejecutó clean verify en un clon limpio de f4e07bb y contrastó las métricas de JaCoCo y el Quality Gate con el panel de SonarQube tras la ejecución de Jorge. Preparó la [auditoría](docs/auditoria-final-s10.md). La revisión documental y la decisión de publicación corresponden al equipo.

## 16/12/2026 — Carlos — Cierre del plan de pruebas (#58)

**Uso de IA:** le pedí a Claude que revisara el repositorio y las presentaciones para ver qué faltaba antes de la entrega. Encontró datos antiguos en el TEST_PLAN y preparó los cambios. También me ayudó a revisar la #82. Yo leí los cambios y los subí.

**Cambios realizados:**
- Flujos de la #4 a la #80 que faltaban en el apartado 3.
- Última ejecución, cobertura y resultado de Sonar de la versión final.
- Pendientes: queda probar en un navegador lo que hacen JavaScript y el CSS.

**Verificación:** solo cambia documentación. Las cifras son las de la auditoría de la #82 sobre `f4e07bb`: 176 pruebas, 0 fallos y BUILD SUCCESS.