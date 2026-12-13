# Auditoría final del proyecto — S10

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
- Estado: integrado, pendiente de cierre documental
  mediante la PR #48.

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
- Estado: implementación integrada, pendiente de
  completar la documentación y revisión final.

### Conclusión de la revisión

Los tres hitos tienen sus correspondientes documentos
y cambios de implementación integrados.

Se han detectado referencias desactualizadas en AI-02
y AI-03. Las PR #48 y #50 están destinadas a completar
el cierre documental.

No se modifican estos documentos durante la auditoría
para evitar duplicar el trabajo de otros integrantes.