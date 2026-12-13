# AI-03 — Hito 3 · Mantenimiento de la calidad con IA agéntica
Ingeniería del Software II · Laboratorio 2026-2027

Esta ficha documenta el Hito 3 de IA agéntica, centrado en una intervención de mantenimiento de la calidad sobre código existente.

El hito parte de la línea base de calidad y las incidencias priorizadas en S8, se desarrolla principalmente durante S9 (mantenimiento, evolución y refactorización) y deja evidencias preparadas para su auditoría y cierre en S10.

El objetivo es seleccionar un problema real de calidad,
justificar la intervención de mantenimiento, aplicar la
refactorización y verificar mediante pruebas de regresión
que se conserva el comportamiento funcional.

## 1. Identificación

- Equipo / empresa: ForjaBiteCompany.
- Integrantes: Jorge Martín Sánchez, Alberto José Ramos Fernández, Alejandro Jiménez García-Oliva, Diego López Barriocanal y Carlos Ramos Cabañas (según AI-02).
- Repositorio: https://github.com/albertojramosf06-source/ForjaBiteCompany
- Rama de trabajo: refactor/hito3-complejidad-usuario.
- Commit / versión de partida: 04a014b (línea base Sonar del 12/12/2026, #49). La rama se creó originalmente desde 877f0e1 y se actualizó con main el 12/12/2026 (c3336a3). El refactor (68d17da) parte de c3336a3, cuyo código es idéntico al de 04a014b (comprobado con `git diff` el 13/12/2026).
- Problema de calidad / deuda / issue seleccionada: #46: complejidad cognitiva de 20 en UsuarioService.registrar(), frente al límite de 15.
- Regla Sonar, métrica o referencia asociada, si procede: java:S3776, complejidad cognitiva (identificada en el QUALITY_PLAN de #45).
- Quality Profile activo: Java: Perfil_AlquilaYa; XML: Sonar way.
- Quality Gate aplicado: PlayTime-Code-Gate.
- Responsable principal del Hito 3: Diego López Barriocanal (asignado en #46).
- Participantes y contribución de cada uno: Diego: análisis preliminar S8, creación de #46 y #47, localización del método y preparación de AI-03. Alberto: diagnóstico humano y consulta a Claude. Alejandro: configuración de JaCoCo (#44). Jorge: configuración de Sonar e importación de cobertura (#49). Carlos: revisión de #47 y actualización del Plan de Calidad en #45. Diego: aprobación de la alternativa B, refactorización (68d17da) e integración de #47 (12/12/2026). Alberto: correcciones y cierre de #45, actualización de esta ficha con Claude, `clean verify` y análisis de Sonar posterior al refactor (13/12/2026).

## 2. Punto de partida y selección del objetivo

Completar antes de pedir al agente una propuesta de intervención.

Nota de trazabilidad: la selección inicial se hizo el 09/12/2026. La información de la nueva medición se añade el 12/12/2026, después de la consulta original a Claude; no se presenta como información disponible antes de esa consulta.

### Evidencia de partida

- Referencia en docs/quality/QUALITY_PLAN.md: apartados 9.3, 9.5, 9.6, 9.7 y 9.9 de #45, integrada en main el 13/12/2026 (ffe1a8a). [Procedimiento y evidencias de #49](../quality/evidencias/sonar-s8/README.md).
- Línea base Sonar utilizada: 1 bug, 13 Code Smells, 14 incidencias, duplicación 0 %, cobertura global 94,9 %. Seguridad A, fiabilidad C y mantenibilidad A. El 0 % del 09/12 es histórico y corresponde a la ausencia de importación de JaCoCo.
- Fecha del análisis: 12/12/2026 (Jorge, #49).
- Rama / commit analizado: 04a014b, rama de #49, resultado publicado bajo main en Sonar. #49 ya integrada. Análisis preliminar del 09/12: 877f0e1.
- Quality Profile activo: Perfil_AlquilaYa (Java); Sonar way (XML).
- Reglas relevantes del Quality Profile relacionadas con el problema seleccionado: java:S3776, complejidad cognitiva máxima de 15.
- Quality Gate aplicado: PlayTime-Code-Gate.
- Estado del Quality Gate: FAIL.
- Condición(es) del Quality Gate relevantes para el análisis, si procede: 6 incidencias nuevas (máximo 0), 1 bug (máximo 0), 13 Code Smells (máximo 10).
- Métrica, issue o deuda relevante: complejidad cognitiva de 20; máximo permitido 15.
- Archivo / componente afectado: src/main/java/es/uclm/rental_platform/service/UsuarioService.java, método privado registrar(), línea 40 en la versión observada.

### Motivo de selección

Redacción de apoyo del 12/12, basada en #46, #45 y la propuesta registrada; pendiente de ratificación por Diego.

- Qué problema se observa: Sonar detecta complejidad cognitiva de 20 en registrar(), superior al límite de 15.
- Por qué es relevante para el producto: el método es compartido por los registros de inquilinos y propietarios.
- Por qué se prioriza ahora: es una incidencia de mantenibilidad priorizada en S8 y seleccionada en #46.
- Qué impacto puede tener si no se trata: dificulta entender y modificar las validaciones y aumenta el riesgo de regresión en cambios futuros.
- Por qué su alcance es adecuado para el Hito 3: se puede intervenir sobre un método concreto sin añadir funcionalidad, con pruebas existentes y una métrica comparable.

### Comprensión de Quality Profile y Quality Gate

El equipo debe identificar y comprender la configuración de calidad que se está aplicando al proyecto. No es obligatorio modificar el Quality Profile ni el Quality Gate, pero sí saber interpretar su función y justificar cualquier cambio realizado.

- Quality Profile activo: Perfil_AlquilaYa (Java); Sonar way (XML).
- Lenguaje(s) al que se aplica: Java y XML, respectivamente; la incidencia seleccionada afecta a Java.
- Reglas relevantes activas para el problema seleccionado: java:S3776.
- ¿Se ha revisado alguna regla concreta del perfil?: identificada en #45; pendiente de confirmar la revisión directa de su ficha en Sonar.
- Regla(s) revisada(s) y motivo: java:S3776 (20 frente a 15), objeto de la intervención.
- Quality Gate aplicado: PlayTime-Code-Gate.
- Condición(es) principales del Quality Gate: las tres condiciones incumplidas anteriores; resto pendiente de confirmar.
- Estado del Quality Gate en la línea base: FAIL.
- ¿Qué condición ha fallado, si procede?: las tres condiciones anteriores.
- Interpretación del equipo: pendiente de ratificación. La mejora de una incidencia de mantenibilidad no garantiza superar todo el Quality Gate, pues hay otras incidencias fuera de alcance.
- ¿Se ha modificado el Quality Profile o el Quality Gate?: no en S8; se mantendrán para la comparación.
- Si se ha modificado, qué se ha cambiado y por qué: no aplica a la línea base.
Recordatorio: el Quality Profile define qué reglas se aplican al análisis; el Quality Gate define qué condiciones debe cumplir el resultado para considerarse aceptable. No deben modificarse únicamente para “obtener verde”.

### Comprobación de que es un buen candidato

- [x] Está respaldado por una evidencia real de calidad.
- [x] La causa puede localizarse y comprenderse.
- [ ] El cambio previsto tiene un alcance acotado (confirmar al aprobar el plan).
- [ ] No exige añadir funcionalidad innecesaria (confirmar alcance).
- [ ] Requiere una decisión técnica justificable (aprobación pendiente).
- [x] Su efecto puede comprobarse mediante pruebas.
- [x] Permite comparar evidencia de calidad antes/después.

## 3. Diagnóstico humano previo

Esta sección debe completarse antes de solicitar el análisis del agente.

Realizado por Alberto José Ramos Fernández el 09/12/2026. Claude explicó antes cómo se calcula la complejidad cognitiva con un ejemplo genérico (no con este método) y después pasó las notas de Alberto a esta plantilla, sin añadir causas ni soluciones.

Se conserva el diagnóstico de Alberto, incluidos sus campos pendientes. Las aclaraciones posteriores no deben atribuirse al diagnóstico original.

### Comprensión del problema

- Qué significa la issue / métrica / deuda: Pendiente.
- Causa probable: hay un if anidado dentro de otro if, en la parte de la validación del DNI. Recuento propio inicial: 16. Tras la explicación del agente (sección 5) se corrigió a 20, que coincide con Sonar: no se habían contado las secuencias de || (+1 cada una).
- Código o responsabilidades implicadas: UsuarioService.registrar() (líneas 40–99). El método se dedica a detectar errores: campos obligatorios vacíos o mal formulados, ya sea por tamaño o por invalidez.
- Comportamiento funcional que debe conservarse: Pendiente.
- Riesgo técnico actual: Pendiente.
- Impacto estimado en mantenibilidad / fiabilidad / seguridad / otro: Pendiente.

### Alternativas consideradas por el equipo

| Alternativa | Ventajas | Inconvenientes / riesgos | Verificación necesaria |
|---|---|---|---|
| Convertir campos como el DNI en objetos que tengan que cumplir sus propias reglas (que sea válido, de un tamaño determinado…), y así con todos los campos | Pendiente | Pendiente | Pendiente |

### Propuesta humana inicial

1. La alternativa anterior es la única que se planteó en el diagnóstico.
Alternativa preferida inicialmente: Pendiente.

Justificación: Pendiente.

## 4. Contexto proporcionado al agente

- [x] Repositorio abierto.
- [x] Rama correcta (código de main, commit edb89fe, según el registro original).
- [x] AGENTS.md y skills aplicables.
- [x] docs/quality/QUALITY_PLAN.md.
- [x] Evidencia de Sonar / issue / métrica seleccionada (complejidad cognitiva 20 frente a 15, tabla 9.5 del QUALITY_PLAN de la PR #45).
- [ ] Quality Profile activo y reglas relevantes.
- [ ] Quality Gate aplicado y condición(es) relevantes.
- [x] Código afectado y contexto necesario.
- [x] Pruebas existentes relacionadas.
- [x] Diagnóstico humano ya realizado.
Herramienta / agente: Claude.

Entorno: conversación de Claude (claude.ai) con acceso de lectura al repositorio.

Modelo, si procede: Claude Opus 5.5 (según el registro original).

Aclaración del 12/12: la referencia de calidad para la intervención es ahora 04a014b (#49). Se conserva edb89fe como contexto histórico de la consulta a Claude, sin afirmar que el agente recibió un commit posterior a aquella consulta.

### Prompt principal

Resumen fiel: una vez registrado el diagnóstico de la sección 3, Alberto preguntó al agente qué le parecía su idea y por qué su recuento daba 16 si Sonar indicaba 20. No se pidió ni se realizó ninguna modificación de código; la implementación queda pendiente de aprobación humana.
El prompt debe pedir análisis y alternativas antes de modificar archivos, y debe exigir aprobación humana previa a cualquier implementación.

## 5. Análisis y propuesta del agente

### Interpretación del problema

- Qué regla / problema identifica: complejidad cognitiva de UsuarioService.registrar() = 20, superior al máximo de 15.
- Por qué aparece según el agente: suman los if (+1 cada uno), los if anidados (+2) y las secuencias de || (+1 cada una, en las líneas 44–46, 58, 62 y 68–70). El bloque DNI/pasaporte (líneas 66–87) aporta 12 de los 20 puntos por el anidamiento. Las cuatro secuencias de || explican la diferencia entre el recuento humano (16) y Sonar (20).
- Impacto real que atribuye: mantenibilidad. El método es difícil de leer y de modificar; no se ha detectado un fallo funcional por esta causa.
- Relación con el contexto del proyecto: inquilinos y propietarios comparten este método, así que cualquier cambio afecta a los dos registros.
- Relación con QUALITY_PLAN.md: incidencia de prioridad alta en la tabla 9.5 y candidata del Hito 3 en 9.7.
- Relación con el Quality Profile y las reglas activas: no consultado.
- Relación con el Quality Gate, si procede: no consultado.

### Alternativas propuestas

| Alternativa propuesta por el agente | Ventajas | Riesgos / inconvenientes | Pruebas sugeridas |
|---|---|---|---|
| A. Objetos valor (Dni, Email, Contrasena…) que se validan al crearse (la idea de la sección 3) | Cada regla en su sitio; reutilizable (por ejemplo, en iniciarSesion); se prueban por separado | Alcance grande: entidad JPA, base de datos, formularios y muchos tests; puede cambiar el orden de los mensajes de error; AGENTS.md pide no cambiar la arquitectura sin decidirlo | Toda la batería existente más pruebas propias de cada objeto |
| B. Extraer la validación del documento (líneas 66–87) a un método privado propio | registrar() bajaría a unos 8 y el método nuevo quedaría en unos 12; no cambian la entidad, la base de datos ni los mensajes | El bloque del DNI asigna paisEmisor = "ES": el método nuevo debe devolver ese valor o se rompe el guardado del DNI | clean verify con las 59 pruebas (DNI, pasaporte, país, tipo de documento y CP-06) y nuevo análisis de Sonar |

### Recomendación del agente

- Opción recomendada: B.
- Justificación: resuelve el problema seleccionado con un cambio acotado y sin tocar la arquitectura ni los mensajes de error.
- Archivos que propone modificar: src/main/java/es/uclm/rental_platform/service/UsuarioService.java.
- Pruebas / regresión que propone ejecutar: .\mvnw.cmd clean verify (59 pruebas) y repetir Sonar para comprobar que registrar() queda en 15 o menos.

## 6. Comparación humano–agente y decisión aprobada

### Comparación de los análisis

| Aspecto | Diagnóstico humano | Análisis del agente | Coincidencia / diferencia |
|---|---|---|---|
| Causa | if anidado en la validación del DNI; recuento inicial 16 | Anidamiento del bloque DNI/pasaporte (12 de 20) y secuencias de \|\|; total 20 | Coinciden en el anidamiento; el humano no contaba las secuencias de \|\| y corrigió su recuento a 20 |
| Impacto | Pendiente | Mantenibilidad | Pendiente |
| Alternativas | Objetos valor para cada campo | A: objetos valor; B: extraer la validación del documento | Misma idea de fondo (sacar las validaciones de registrar()); difieren en el alcance |
| Riesgos | Pendiente | Alcance grande en A; paisEmisor en B | Pendiente |
| Verificación | Pendiente | 59 pruebas y nuevo análisis de Sonar | Pendiente |

### Revisión humana de la propuesta

- [x] Coincidimos con la propuesta del agente.
- [ ] La modificamos antes de implementarla.
- [ ] La rechazamos y elegimos otra alternativa.
- [ ] Decidimos no intervenir y justificamos la deuda / posposición.

**Qué se acepta:** alternativa B, aprobada por Diego López Barriocanal el 12/12/2026.

**Qué se modifica o rechaza:** se descarta la alternativa A por requerir cambios de mayor alcance.

**Justificación de la decisión:** la alternativa B permite reducir la complejidad cognitiva sin modificar el comportamiento funcional ni la arquitectura del proyecto.

### Plan final aprobado

1. Ejecutar las pruebas existentes antes de la intervención.
2. Extraer la validación del DNI y pasaporte a un método privado que devuelva el país emisor.
3. Revisar los cambios y ejecutar las 59 pruebas de regresión.
4. Ejecutar Sonar, comparar los resultados y actualizar la documentación y las evidencias.

### Límites de la intervención

- Qué archivos / componentes se pueden modificar: propuesta: UsuarioService.java como único archivo de producción; documentación y evidencias del hito. Cualquier cambio en pruebas se justificará y revisará previamente.
- Qué queda fuera de alcance: entidad, arquitectura, base de datos, interfaz, reglas de registro, otras incidencias y cambios al Quality Profile o Quality Gate.
- Qué comportamiento debe permanecer inalterado: registros de inquilinos y propietarios, validaciones y su orden, mensajes de error, normalización, asignación de ES al DNI, duplicados, persistencia y hash de contraseña.
- Qué comprobaciones son obligatorias antes de integrar: revisión humana del plan y del diff, clean verify, Sonar antes/después y comprobación de la regla java:S3776.

## 7. Implementación o refactorización supervisada

### Tipo de mantenimiento

- [ ] Preventivo.
- [ ] Perfectivo.
- [ ] Refactorización orientada a calidad interna.
- [ ] Resolución de deuda técnica documentada.
- [ ] Otro:

### Cambios realizados

| Archivo / componente | Cambio realizado | Motivo |
|---|---|---|
| `src/main/java/es/uclm/rental_platform/service/UsuarioService.java` | Nuevo método privado `validarDocumento(tipoDocumento, paisEmisor, numeroDocumento)` con la validación del DNI y del pasaporte; devuelve el país emisor (`ES` para el DNI, el código normalizado para el pasaporte). `registrar()` lo llama en el mismo punto que antes, antes de comprobar duplicados. Commit `68d17da` (Diego, 12/12/2026). | Reducir la complejidad cognitiva de `registrar()` (`java:S3776`) con la alternativa B. |
| Mismo archivo | Reordenación de los imports. | No forma parte del plan; sin efecto funcional. |

### Revisión del diff

- [ ] El cambio corresponde al problema seleccionado.
- [ ] No se ha ampliado innecesariamente el alcance.
- [ ] No se ha añadido funcionalidad no solicitada.
- [ ] El comportamiento observable esperado se mantiene.
- [ ] El equipo comprende el cambio realizado.
- [ ] No se han eliminado tests para facilitar el cambio.
- [ ] No se han debilitado aserciones o requisitos.
- [ ] No se han ocultado o suprimido issues solo para mejorar métricas.
- [ ] No aparecen archivos generados, temporales o ajenos.

### Problemas o ajustes durante la implementación

| Problema detectado | Decisión / corrección |
|---|---|
| Reordenación de los imports | No estaba en el plan. No cambia el comportamiento; pendiente de que el equipo decida si se mantiene. |
| El método nuevo tiene una sangría distinta a la del resto de la clase y hay una línea en blanco de más | Formato, sin efecto funcional. Pendiente de corregir. |
| `validarDocumento()` reasigna su parámetro `paisEmisor` | Puede generar una incidencia nueva en Sonar. Revisar en el nuevo análisis (§9). |

Observaciones registradas al revisar el diff el 13/12/2026 (Alberto, con Claude). Estimación del agente, no medida por Sonar: `registrar()` ≈ 8 y `validarDocumento()` ≈ 12, ambos por debajo de 15.

## 8. Pruebas de regresión y verificación

### Riesgo de regresión identificado

- Qué podría romperse con la intervención: propuesta de riesgo: perder la asignación paisEmisor = "ES" para DNI o alterar el país normalizado, el orden de validación o los mensajes de error.
- Qué comportamiento debe protegerse: mismo resultado del registro y mismas excepciones para entradas válidas e inválidas. Pendiente de validar tras el cambio.

### Pruebas existentes reutilizadas

- Previstas según revisión de Carlos: CP-01 a CP-24 y CP-30 a CP-32, además de la batería completa de 59 pruebas.
- Ejecución tras el refactor: Alberto, 13/12/2026 a las 17:34, sobre `ffe1a8a` (main con #47 y #45 integradas; el código de producción es el de `68d17da`). 59 pruebas sin fallos ni errores, lo mismo que indicaba Diego en el mensaje del merge de #47. No se presentan resultados de #49 como resultados posteriores a la refactorización.

### Pruebas añadidas o modificadas

| Prueba | Qué protege | Motivo |
|---|---|---|
| Ninguna | — | El commit `68d17da` solo modifica `UsuarioService.java`; no se añaden ni modifican pruebas. |

### Ejecución reproducible

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean verify
```

- Resultado de tests: 59 pruebas, 0 fallos, 0 errores y 0 omitidas: `UsuarioServiceTests` 31, `UsuarioControllerTests` 15, `UsuarioRepositoryTests` 6, `SesionControllerTests` 5, `UsuarioControllerErrorTests` 1 y `RentalPlatformApplicationTests` 1.
- Resultado del build: `BUILD SUCCESS` (18,1 s, terminado el 13/12/2026 a las 17:34:26); JaCoCo genera su informe en la fase `verify`.
- Número de tests, si procede: 59.
- Fallos / errores: 0 / 0.
- Observaciones: `.\mvnw.cmd clean verify` ejecutado por Alberto en su equipo con Java 25.0.4.1 (el proyecto compila con `release 17`). Los avisos de «violación de índice de unicidad» del registro son esperados: los provocan a propósito las pruebas de duplicados.

### Evidencia de no regresión

- Caso funcional relevante comprobado:
- Resultado esperado:
- Resultado obtenido:
- Qué demuestra:

## 9. Nuevo análisis de calidad y comparación antes/después

### Ejecución de Sonar

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd sonar:sonar   # con el token en la variable de entorno SONAR_TOKEN
```

- Ejecutado por: Alberto, 13/12/2026 a las 17:41, sobre `ffe1a8a` (rama `main`).
- Servidor: SonarQube 10.4.1.88267; tarea `7a06608e-659f-4ed7-a2b8-c4bf7a1740a7`, análisis `995575ba-3c56-4f70-943e-aa583c847f37` (`ANALYSIS SUCCESSFUL`).
- Evidencias: [overview](../quality/evidencias/hito3/01-overview.jpg), [`java:S3776` cerrada](../quality/evidencias/hito3/02-s3776-cerrada.jpg), [incidencias abiertas de `UsuarioService`](../quality/evidencias/hito3/03-issues-usuarioservice.jpg) y [actividad del proyecto](../quality/evidencias/hito3/04-actividad.jpg). Capturas tomadas por Claude desde el navegador de Alberto.

### Comparación

| Indicador | Antes | Después | Interpretación |
|---|---|---|---|
| Issue / regla seleccionada | java:S3776: 20 (límite 15) | Cerrada (*Fixed*): `registrar()` ya no supera 15 | El problema seleccionado desaparece ([captura 02](../quality/evidencias/hito3/02-s3776-cerrada.jpg)). |
| Maintainability / deuda | A; 13 Code Smells | A; 13 Code Smells; deuda de 125 min | Se cierra `java:S3776`, pero aparece una `java:S5778` más en `UsuarioServiceTests` (línea 357, prueba CP-33 de #44), ajena al refactor. Las incidencias de mantenibilidad de impacto alto pasan de 4 a 3. Deuda: 130 min el 09/12 y 125 min ahora. |
| Cobertura | 94,9 % | 94,9 % | Sin cambios. |
| Duplicación | 0,0 % | 0,0 % | Sin cambios. |
| Quality Profile | Perfil_AlquilaYa (Java); Sonar way (XML) | Perfil_AlquilaYa (Java, reglas sin cambios desde el 06/06/2026); Sonar way (XML) | El mismo. |
| Quality Gate | FAIL (PlayTime-Code-Gate) | FAIL (PlayTime-Code-Gate) | El mismo Gate; sigue fallando por condiciones ajenas al Hito 3. |
| Condición(es) relevantes del Quality Gate | 6 nuevas / máx. 0; 1 bug / máx. 0; 13 Code Smells / máx. 10 | 6 nuevas / máx. 0; 1 bug / máx. 0; 13 Code Smells / máx. 10 | Sin cambios. El código nuevo se cuenta desde la versión anterior (18/11/2026). |
| Otro indicador relevante | 14 incidencias totales; 59 pruebas en #49 | 14 incidencias totales; 59 pruebas; complejidad cognitiva total 32 | La complejidad total no baja (32 el 09/12 y el 13/12): extraer el método la reparte entre `registrar()` y `validarDocumento()`, y ninguno supera 15. |

### Consistencia de la comparación

- ¿Se ha utilizado el mismo Quality Profile antes y después?: Sí (`Perfil_AlquilaYa`, sin cambios en sus reglas desde el 06/06/2026).
- ¿Se ha utilizado el mismo Quality Gate antes y después?: Sí (`PlayTime-Code-Gate`).
- Si alguno ha cambiado, justificar el motivo y explicar cómo afecta a la comparación: no ha cambiado ninguno.

Observaciones de trazabilidad (historial de Sonar consultado el 13/12/2026):

- El análisis del 12/12/2026 a las 18:22 está registrado con el commit `c3336a3`, que aún no tenía el refactor, pero en él `java:S3776` ya aparece como cerrada. Lo más probable es que se analizara la copia local con el cambio sin commitear (`68d17da` es de las 18:32). Pendiente de que Diego lo confirme.
- El análisis de Jorge del 12/12/2026 a las 10:13 (`04a014b`, #49) ya no aparece en el historial: el servidor conserva un solo análisis por día. Sus datos están en las capturas de #49.
- El análisis del 18/11/2026 corresponde al commit `10a3083`.

### Resultado sobre el problema seleccionado

- [ ] Resuelto.
- [ ] Mejorado parcialmente.
- [ ] Se mantiene, pero la decisión queda justificada.
- [ ] Ha aparecido un efecto no esperado que requiere revisión.

**Propuesta pendiente de confirmar por el equipo:** resuelto.

Interpretación del cambio (propuesta): `registrar()` deja de concentrar la validación del documento y Sonar cierra `java:S3776` sin que aparezcan incidencias nuevas en el código modificado. El resto de indicadores no cambia.

¿La mejora de la métrica corresponde realmente a una mejora del código? (propuesta): Sí.

Justificación (propuesta): la regla deja de saltar porque el método se ha dividido, no porque se haya ocultado o aceptado la incidencia, y las 59 pruebas siguen pasando. La mejora es local: el número total de code smells no baja por una incidencia de pruebas ajena al refactor, y el Quality Gate sigue fallando por otras condiciones.

La comparación debe hacerse sobre el mismo proyecto y un contexto equivalente. Si cambia la rama, el commit, el alcance analizado o cualquier condición relevante, debe explicarse.

## 10. Actualización de documentación y deuda técnica

docs/quality/QUALITY_PLAN.md
- [x] Se ha actualizado la incidencia / deuda seleccionada (§9.6: refactor integrado en #47; falta el Sonar posterior).
- [x] Se ha registrado la decisión adoptada (§9.6 y §9.7, #45).
- [ ] Se ha añadido la evidencia antes/después.
- [ ] Se ha registrado el Quality Profile y Quality Gate utilizados cuando sean relevantes.
- [ ] Se ha indicado el commit / fecha correspondiente.
- [ ] Se han actualizado responsables o acciones, si procede.

### Deuda pendiente

- Qué queda pendiente después del Hito 3:
- Qué se acepta conscientemente:
- Motivo:
- Prioridad futura:

## 11. Evidencias

| Evidencia | Captura / enlace |
|---|---|
| Línea base Sonar / evidencia inicial | #49; [cobertura global](../quality/evidencias/sonar-s8/09-cobertura-global.jpg) |
| Quality Profile y reglas relevantes | QUALITY_PLAN §9.5 de #45 |
| Quality Gate y condiciones relevantes | #49 y QUALITY_PLAN §9.4 de #45 |
| Problema / issue / deuda seleccionada | #46 |
| Diagnóstico humano previo | §3, registro de Alberto |
| Prompt y análisis del agente | §4 y §5, registro original de Claude |
| Comparación humano–agente | §6; alternativa B aprobada por Diego el 12/12/2026 (quedan campos pendientes en la tabla) |
| Plan final aprobado | §6, «Plan final aprobado» |
| Diff / refactorización realizada | [68d17da](https://github.com/albertojramosf06-source/ForjaBiteCompany/commit/68d17da) |
| Pruebas de regresión | §8: `clean verify` de Alberto del 13/12/2026 sobre `ffe1a8a` (59 pruebas, 0 fallos) |
| clean verify correcto | §8: `BUILD SUCCESS` el 13/12/2026 a las 17:34 |
| Sonar antes/después | Antes: #49. Después: análisis del 13/12/2026 ([overview](../quality/evidencias/hito3/01-overview.jpg), [S3776 cerrada](../quality/evidencias/hito3/02-s3776-cerrada.jpg), [incidencias de UsuarioService](../quality/evidencias/hito3/03-issues-usuarioservice.jpg), [actividad](../quality/evidencias/hito3/04-actividad.jpg)) |
| QUALITY_PLAN.md actualizado | #45 (§9.6 y §9.7), integrada el 13/12/2026 |
| Pull Request / revisión | #47; comentario de Carlos del 12/12/2026 |

## 12. Pull Request, integración y revisión

- PR: #47
- Issue / deuda vinculada: #46
- Rama origen: refactor/hito3-complejidad-usuario
- Rama destino: main
- Revisor/a: Carlos Ramos Cabañas (comentario del 12/12/2026, sin aprobación)
- Estado: integrada en main el 12/12/2026 a las 18:48 por Diego (merge 6f086f4), sin aprobación formal en GitHub: la única revisión fue el comentario de Carlos, que no la aprobaba por estar a medias.

### Revisión de la PR

- [ ] El problema de calidad está claramente identificado.
- [ ] La intervención está justificada.
- [ ] El alcance es correcto.
- [ ] El diff es comprensible y acotado.
- [ ] Las pruebas de regresión son suficientes.
- [ ] Build y tests son correctos.
- [ ] Existe evidencia Sonar antes/después.
- [ ] El Quality Profile y Quality Gate utilizados están identificados y comprendidos.
- [ ] Cualquier cambio de Quality Profile / Quality Gate está justificado y no busca únicamente mejorar métricas.
- [ ] La documentación afectada está actualizada.
- [ ] El uso de IA está declarado.
- [ ] Las decisiones humanas relevantes son trazables.

### Observaciones del revisor

- Carlos solicita actualizar línea base y descripción, incorporar main, corregir Markdown, completar diagnóstico y confirmar la alternativa B y el plan.
- Recomienda CP-01 a CP-24 y CP-30 a CP-32, y preservar paisEmisor = "ES" para DNI. Comentario completo.

## 13. Conclusión y defensa

### Conclusión

- Problema de calidad seleccionado:
- Por qué se priorizó:
- Qué diagnosticó inicialmente el equipo:
- Qué aportó el agente:
- En qué coincidieron o discreparon ambos análisis:
- Qué decisión humana fue más importante:
- Qué cambio se realizó:
- Cómo se protegió frente a regresiones:
- Qué cambió en Sonar / calidad:
- Qué Quality Profile y Quality Gate se utilizaron y cómo influyeron en el análisis:
- Qué deuda queda pendiente:

### Estado final

- [ ] Problema real de calidad seleccionado y justificado.
- [ ] Diagnóstico humano realizado antes de usar IA.
- [ ] Análisis agéntico documentado.
- [ ] Comparación humano–agente realizada.
- [ ] Plan aprobado explícitamente.
- [ ] Cambio / refactorización revisado.
- [ ] Pruebas de regresión ejecutadas.
- [ ] Build completo correcto.
- [ ] Sonar ejecutado antes y después.
- [ ] Quality Profile identificado y reglas relevantes comprendidas.
- [ ] Quality Gate identificado e interpretado correctamente.
- [ ] Cualquier cambio de Quality Profile / Quality Gate está justificado.
- [ ] Resultado interpretado, no solo capturado.
- [ ] QUALITY_PLAN.md actualizado.
- [ ] Evidencias completadas.
- [ ] PR revisable / integrada según corresponda.

### Resumen breve para defensa

- Problema seleccionado:
- Evidencia inicial:
- Diagnóstico humano:
- Qué propuso el agente:
- Qué aceptó / modificó / rechazó el equipo:
- Cambio realizado:
- Regresión ejecutada:
- Resultado Sonar antes/después:
- Quality Profile / Quality Gate utilizados:
- Conclusión:

### Regla final

La IA puede analizar y proponer una intervención de mantenimiento, e incluso implementarla tras aprobación, pero no puede decidir por sí sola qué problema merece ser corregido ni validar su propio resultado.

El equipo debe seleccionar, diagnosticar, comparar, aprobar, verificar y justificar la intervención con evidencias de regresión y calidad antes/después.
