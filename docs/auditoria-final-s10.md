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

La comprobación del arranque de la aplicación y la
revisión final de calidad se realizarán a continuación.