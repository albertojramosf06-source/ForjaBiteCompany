# Auditoría final del proyecto — S10

El 16/12/2026 se verificó main en f4e07bb tras integrar las PR #79 y #81. Las 176 pruebas pasaron sin fallos, errores ni omisiones. Véase el apartado 9.

**Verificación histórica (15/12/2026):** 150 pruebas correctas sobre el commit 5e25769. Véase el apartado 8. Los apartados anteriores conservan las evidencias históricas.

## 1. Identificación

- Proyecto: ForjaBiteCompany.
- Responsable de la auditoría: Alejandro Jiménez García-Oliva.
- Fecha: 13/12/2026.
- Rama auditada: main.
- Commit auditado: ffe1a8a.

## 2. Entorno de trabajo

- Sistema operativo: Windows 11.
- Java: 17.0.12 LTS.
- Maven Wrapper: Maven 3.9.16.
- Entorno de desarrollo: Visual Studio Code.

## 3. Auditoría desde un entorno limpio

Se ha clonado el repositorio en una carpeta nueva e
independiente del proyecto original.

### Comprobaciones realizadas

- [x] Clonado correcto del repositorio.
- [x] Rama main actualizada.
- [x] Ausencia de cambios locales.
- [x] Identificación del commit auditado.
- [x] Compilación correcta.
- [x] Ejecución de pruebas automatizadas.
- [x] Generación de informes Surefire.
- [x] Generación del informe JaCoCo.

### Comando de verificación

`.\mvnw.cmd clean verify`

### Resultados

| Indicador | Resultado |
|---|---|
| Pruebas ejecutadas | 59 |
| Fallos | 0 |
| Errores | 0 |
| Pruebas omitidas | 0 |
| Tiempo de ejecución | 37,715 segundos |
| Compilación | BUILD SUCCESS |
| Cobertura de instrucciones | 96 % |
| Cobertura de ramas | 100 % |
| Líneas cubiertas | 131 de 141 |

Los informes de Surefire se han generado correctamente
en target/surefire-reports.

El informe JaCoCo está disponible en
target/site/jacoco/index.html.

### Interpretación

La compilación y las pruebas funcionan correctamente
desde una copia recién clonada del repositorio.

Se mantienen los porcentajes de cobertura de instrucciones
y ramas obtenidos en S7 tras la refactorización del Hito 3.

Quedan 10 líneas sin cubrir. La cobertura obtenida no
garantiza la ausencia de defectos.

## 4. Verificación funcional

La aplicación se ha ejecutado mediante:

`.\mvnw.cmd spring-boot:run`

El servidor Tomcat ha arrancado correctamente en el
puerto 8080 en 4,703 segundos.

| Comprobación | Resultado |
|---|---|
| Acceso a la página principal | Correcto |
| Registro de usuarios | Correcto |
| Selector de documento DNI | Correcto |
| Rechazo de DNI incorrecto | Correcto |
| Registro de propietarios | Correcto |
| Inicio de sesión válido | Correcto |
| Rechazo de credenciales incorrectas | Correcto |
| Detención de la aplicación | Correcto |

Las comprobaciones se han realizado manualmente desde
el navegador. No se han detectado defectos en los
casos comprobados.

## 5. Verificación de calidad con SonarQube

Se ha accedido al servidor SonarQube de la UCLM
mediante la VPN GlobalProtect.

Se ha consultado el análisis realizado por Alberto
el 13/12/2026 a las 17:41, correspondiente al commit
ffe1a8a según la documentación del equipo.

No se ha ejecutado un nuevo análisis ni se han
modificado las reglas de calidad.

| Indicador | Resultado |
|---|---|
| Cobertura global | 94,9 % |
| Cobertura del código nuevo | 100 % |
| Duplicación | 0 % |
| Seguridad | A |
| Fiabilidad | C |
| Mantenibilidad | A |
| Bugs | 1 |
| Code Smells | 13 |
| Incidencias nuevas | 6 |
| Quality Gate | FAILED |

### Interpretación del Quality Gate

El Quality Gate incumple tres condiciones:

- 6 incidencias nuevas, cuando el máximo es 0.
- 1 bug, cuando el máximo es 0.
- 13 Code Smells, cuando el máximo es 10.

### Deuda técnica pendiente

Sonar identifica un posible desbordamiento de pila
en una expresión regular de UsuarioService.java,
en la línea 17.

La incidencia está abierta, tiene gravedad Major
y un esfuerzo estimado de 20 minutos según Sonar.

No se ha reproducido este fallo durante la auditoría.

Se recomienda revisar esta incidencia en una futura
intervención de mantenimiento, previa aprobación
del equipo.

No se han modificado el código de producción,
las pruebas ni las condiciones del Quality Gate.

Queda pendiente confirmar el análisis de calidad
sobre la versión definitiva de entrega.

## 6. Revisión de los tres hitos

### Hito 1 — Implementación funcional (AI-01)

- Issue relacionada: #10.
- PR integrada: #25.
- Revisión humana realizada por Carlos.
- Registro de usuarios comprobado durante la auditoría S10.
- Estado: implementado, revisado e integrado.

### Hito 2 — Pruebas y verificación (AI-02)

- Issues relacionadas: #41 y #43.
- PR integradas: #42 y #44.
- Pruebas automatizadas, Surefire y JaCoCo comprobados.
- Resultado de la auditoría: 59 pruebas correctas.
- Cobertura de instrucciones: 96 %.
- Cobertura de ramas: 100 %.
- Estado: integrado y cierre documental completado mediante la PR #48 el 14/12/2026.

### Hito 3 — Mantenimiento y calidad (AI-03)

- Issue relacionada: #46.
- PR del refactor: #47, integrada en main.
- Problema seleccionado: complejidad cognitiva
  de UsuarioService.
- Las 59 pruebas siguen funcionando tras el refactor.
- Sonar registra la resolución de la incidencia
  de complejidad cognitiva según la documentación
  de la PR #50.
- Quality Gate: FAILED.
- Estado: implementación y cierre documental integrados mediante #47, #50 y #52. Regresión documentada en #56.

### Conclusión de la revisión

Los tres hitos tienen sus correspondientes documentos
y cambios de implementación integrados.

Se han detectado referencias desactualizadas en AI-02
y AI-03. Las PR #48 y #50 están destinadas a completar
el cierre documental.

No se modifican estos documentos durante la auditoría
para evitar duplicar el trabajo de otros integrantes.

## 7. Ampliación de la auditoría tras la revisión (14/12/2026)

### 7.1. Evidencias de la auditoría

- [Siete capturas de la auditoría S10](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/51#issuecomment-7679503353).
- [Captura de cobertura global de SonarQube (94,9 %)](https://github.com/albertojramosf06-source/ForjaBiteCompany/blob/b8faecd02843c54ce12875640d301ae8b31486ac/docs/quality/evidencias/hito3/01-overview.jpg).

La captura de SonarQube de la PR #51 muestra un
100 % de cobertura sobre 8 líneas de código nuevo.
La cobertura global del proyecto es del 94,9 %.

Ambas métricas corresponden a ámbitos diferentes.
Se conservan los resultados originales de la auditoría
del 13/12/2026, sin atribuirlos a una versión posterior.

### 7.2. Revisión del repositorio

- Se ha actualizado la rama de auditoría con origin/main
  (commit 02603ac).
- Se ha resuelto el conflicto en AI_USAGE.md conservando
  las aportaciones de Alejandro y Carlos.
- Se ha comprobado el estado de los archivos versionados
  mediante git ls-files.
- No se han detectado archivos temporales ni generados
  según los patrones comprobados.
- No se han encontrado archivos con nombres asociados
  a credenciales o claves privadas.
- La búsqueda mediante git grep no ha encontrado
  coincidencias con los patrones de tokens de GitHub,
  SonarQube y claves privadas comprobados.

Estas comprobaciones son una revisión básica de los
archivos actuales y no garantizan la ausencia de
secretos en todo el historial del repositorio.

### 7.3. Trazabilidad y seguimiento de las PR

- Hito 1: issue #10 y PR #25, revisada e integrada.
- Hito 2: issues #41 y #43, PR #42 y #44 integradas.
- Hito 3: issue #46 y PR #47 integrada en main.
- La PR #47 se integró sin aprobación formal del
  cambio final, aunque existían observaciones del revisor.
- La PR #51 contiene cinco commits iniciales de
  auditoría, documentación y registro de IA.
- Las ramas y los mensajes de los commits permiten
  identificar las aportaciones de cada integrante.

Actualizaciones posteriores a la auditoría del 13/12:

- [PR #48](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/48):
  cierre documental del Hito 2, revisada e integrada.
- [PR #50](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/50):
  cierre documental del Hito 3, integrado el 15/12/2026.
- [PR #52](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/52):
  actualización del Plan de Calidad tras el Hito 3, integrada el 15/12/2026.
- [PR #56](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/56):
  regresión del Hito 3 documentada por Carlos e integrada.

Estado comprobado inicialmente el 14/12/2026 y actualizado tras las integraciones del 15/12/2026.
Se mantienen los resultados históricos del 13/12/2026.

### 7.4. Revisión de los planes de pruebas y calidad

Según la diapositiva 9 de S10, se comprueba la
coherencia entre el README y los planes del proyecto.

- [TEST_PLAN](testing/TEST_PLAN.md): actualizado el
  14/12/2026 mediante la PR #56. Incluye la regresión
  del Hito 3, 59 pruebas correctas y la comprobación
  mediante un defecto deliberado. Sus resultados
  coinciden con la auditoría del 13/12.

- [QUALITY_PLAN](quality/QUALITY_PLAN.md): recoge
  la cobertura global del 94,9 %, las incidencias,
  la deuda técnica y el Quality Gate FAILED.
  La actualización posterior al Hito 3 se integró mediante la PR #52 el 15/12/2026.

- [README](../README.md): recoge las instrucciones
  de recuperación, construcción y ejecución,
  junto con los resultados de la auditoría S10.

Los tres documentos deberán revisarse nuevamente
cuando se establezca la versión definitiva de entrega.
## 8. Actualizacion de la auditoria de cierre (15/12/2026)

Responsable: Alejandro Jiménez García-Oliva.

### 8.1. Verificacion desde un entorno limpio

Se ha clonado nuevamente el repositorio desde main, en una
carpeta independiente, sobre el commit 5e25769.

Comando ejecutado: `.\mvnw.cmd clean verify`.

| Indicador | Resultado |
|---|---|
| Pruebas ejecutadas | 150 |
| Fallos | 0 |
| Errores | 0 |
| Pruebas omitidas | 0 |
| Compilacion | BUILD SUCCESS |
| Tiempo | 49,611 segundos |
| Cobertura de instrucciones | 98 % |
| Cobertura de ramas | 96 % |
| Cobertura de lineas | 97,23 % |
| Lineas cubiertas | 456 de 469 |
| Clases analizadas | 17 |

La ejecucion termino el 15/12/2026 a las 23:51.

No se han detectado cambios locales, archivos temporales
versionados ni coincidencias con los patrones de credenciales
comprobados. Esta revision no garantiza la ausencia de
secretos en todo el historial.

### 8.2. Estado funcional integrado

| Funcionalidad | Issue | PR integrada |
|---|---|---|
| Publicacion de alojamientos | #5 | #54 |
| Consulta de alojamientos | #14 | #66 |
| Persistencia de reservas | #59 | #67 |
| Reservar alojamiento | #60 | #68 |
| Consultar mis reservas | #62 | #69 |
| Confirmar y rechazar reservas | #61 | #70 |
| Errores junto al campo | #65 | #71 |
| Buscador y disponibilidad | #4 | #72 |
| Pagos y devoluciones simulados | #63 | #73 |
| Lista de deseos | #64 | #74 |

Estas funcionalidades estan integradas en main. La presente
auditoria verifica el build y las pruebas automatizadas.
La comprobacion funcional definitiva se coordina con Jorge.

### 8.3. Revision de los tres hitos agenticos

- AI-01: implementacion funcional del registro de usuarios.
  PR #25 integrada, con revision humana y ampliacion en #36.
- AI-02: pruebas y verificacion. PR #42 y #44 integradas.
  Cierre documental mediante #48. Incluye la mejora humana
  de las pruebas, el defecto deliberado y JaCoCo.
- AI-03: mantenimiento de calidad. Refactor integrado en #47,
  regresion documentada mediante #56 y cierre documental
  mediante #50 y #52. Se conserva la observacion de que #47
  fue integrada sin aprobacion formal del cambio final.

Los resultados historicos de los hitos se conservan asociados
a sus respectivas fechas y versiones, sin sustituirlos por
las metricas del incremento actual.

### 8.4. Cierre pendiente a 15/12/2026

> Actualización del 16/12. Las PR #75, #76 y #77 se integraron en main. El apartado 9 recoge la verificación conjunta, el análisis de Sonar y el nombre de la versión. La lista siguiente conserva el estado del día 15.

- PR #75: planificacion y dependencias.
- PR #76: correccion de pruebas debiles. Carlos documenta
  153 pruebas correctas en su rama, pendiente de integracion.
- PR #77: actualizacion de la documentacion tecnica.
- Analisis definitivo de SonarQube y Plan de Calidad.
- Verificacion conjunta desde un entorno limpio tras integrar
  todas las PR.
- Identificacion de la version de entrega mediante etiqueta
  o release.

No se atribuyen las metricas de Sonar anteriores al commit
actual. El cierre definitivo queda condicionado a la
integracion y verificacion de la version de entrega.

### 8.5. Evidencias

Se han obtenido capturas del commit auditado, resultado
de Maven, informe JaCoCo y comprobacion de limpieza del
repositorio, que se adjuntaran a la PR de cierre.

## 9. Verificación de main tras la #81

El 16/12/2026 se verificó main en f4e07bb tras integrar las PR #79 y #81. Las 176 pruebas pasaron sin fallos, errores ni omisiones.

En un clon nuevo de GitHub, Maven terminó con BUILD SUCCESS a las 10:05 CET en 1 min 11 s. Para reproducirlo desde el repositorio en una copia limpia de la [revisión verificada](https://github.com/albertojramosf06-source/ForjaBiteCompany/commit/f4e07bbef0782daa6055951cdf45503584a76205), ejecutar `./mvnw.cmd clean verify` en PowerShell.

JaCoCo analizó 18 clases y cubrió 515 de 526 líneas (97,91 %) y 185 de 190 ramas (97,37 %). El informe se genera en `target/site/jacoco/index.html`. Estas cifras corresponden al código Java. Las pruebas MVC verifican la composición del menú. La comprobación de la selección activa en JavaScript se hizo con un DOM simulado sobre d3080df, cuyo árbol coincide con f4e07bb.

### Resultado de SonarQube

Capturas disponibles sin VPN del [código nuevo](quality/evidencias/sonar-s10-f4e07bb/nuevo.jpg) y del [código global](quality/evidencias/sonar-s10-f4e07bb/global.jpg).

El 16/12/2026 a las 10:06 CET, el servidor procesó la [tarea de main](http://172.20.48.132:9000/api/ce/task?id=15b50603-c242-4fd4-bdc7-a68b733b75a8) con estado SUCCESS y cero avisos. El análisis `17e48004-9e28-4c89-88cc-3cb936ea5f0d` obtuvo **Quality Gate Failed**.

| Métrica | Resultado | Umbral | Evaluación |
|---|---:|---:|---|
| Incidencias nuevas desde el 18/11 | 352 | 0 | Incumple |
| Bloqueantes incluidas en las nuevas | 7 | 0 | Incumple |
| Cobertura del código nuevo | 98,8 % | ≥ 80 % | Cumple |
| Duplicación del código nuevo | 0,0 % | ≤ 3 % | Cumple |

En el conjunto del código, Sonar registró 97,8 % de cobertura, 0,0 % de duplicación, 451 incidencias de mantenibilidad, ninguna de seguridad o fiabilidad y cero puntos sensibles de seguridad. Sonar combina líneas y condiciones en su cobertura global. JaCoCo las presenta por separado.

Respecto a f81384e, la cobertura global aumentó 0,1 puntos y el recuento de incidencias nuevas pasó de 341 a 352. Las siete bloqueantes corresponden a cabeceras. El [Plan de Calidad](quality/QUALITY_PLAN.md) recoge los archivos y el tratamiento propuesto. La versión de entrega se identifica con el nombre `v1.0.0`.
