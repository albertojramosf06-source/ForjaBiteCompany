# S8 · Línea base con cobertura de JaCoCo

El 12/12/2026 a las 10:13 (hora peninsular), SonarQube registró **94,9 % de
cobertura global** en ForjaByte Company. La [PR #45](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/45)
documenta el análisis preliminar de Diego del 09/12, con 0 % de cobertura
registrada. La nueva medición incorpora el XML generado con la configuración
de Alejandro de la [PR #44](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/44).

## Qué se analizó

- Jorge ejecutó el flujo con asistencia de Codex en la rama local
  `codex/sonar-jacoco-s8`, [commit 04a014b](https://github.com/albertojramosf06-source/ForjaBiteCompany/commit/04a014b5e576971f9fd9c63460b0412e4391beaf).
  Respecto a `main` en `edb89fe`, solo cambió el [pom.xml](../../../../pom.xml).
- El [panel de SonarQube](http://172.20.48.132:9000/dashboard?id=ForjaByte-Company)
  muestra la rama `main` del proyecto `ForjaByte-Company`. Para reproducir esta
  medición hay que usar el commit anterior. La etiqueta del panel por sí sola
  no identifica la rama local.
- SonarQube 10.4.1.88267, tarea `a3a4b3c7-90bb-4ffe-9bff-f731b35ab80a`.

## Cómo repetir la comprobación

Desde la raíz del proyecto, con Java 17 y acceso a la red de la UCLM, ejecutar
en PowerShell los siguientes pasos. El segundo comando Maven publica un nuevo
análisis en el panel compartido. Coordinarlo con el equipo.

```powershell
.\mvnw.cmd clean verify
if ($LASTEXITCODE -ne 0 -or !(Test-Path 'target/site/jacoco/jacoco.xml')) {
    throw 'Revisar el build y el informe XML de JaCoCo antes de continuar.'
}
$token = Read-Host 'Token del proyecto SonarQube' -AsSecureString
try {
    $env:SONAR_TOKEN = [System.Net.NetworkCredential]::new('', $token).Password
    .\mvnw.cmd sonar:sonar
} finally {
    Remove-Item Env:SONAR_TOKEN -ErrorAction SilentlyContinue
    $token.Dispose()
}
```

Maven ejecutó **59 pruebas** con 0 fallos, 0 errores y 0 omitidas. JaCoCo
0.8.13 generó el XML en la fase `verify`. El plugin de Sonar para Maven
4.0.0.4121 leyó la ruta configurada en el POM. Extracto del escaneo del 12/12:

```text
[INFO] 10:13:51.906 Sensor JaCoCo XML Report Importer [jacoco]
[INFO] 10:13:51.911 Importing 1 report(s). Turn your logs in debug mode in order to see the exhaustive list.
[INFO] 10:13:51.952 Sensor JaCoCo XML Report Importer [jacoco] (done) | time=46ms
[INFO] 10:13:53.689 ANALYSIS SUCCESSFUL, you can find the results at: http://172.20.48.132:9000/dashboard?id=ForjaByte-Company
[INFO] BUILD SUCCESS
```

## Cómo interpretar las capturas

| Evidencia | Resultado observado |
|---|---|
| [09 · Overall Code](09-cobertura-global.jpg) | Cobertura global del 94,9 %, duplicación del 0,0 % y Quality Gate **Failed**. |
| [10 · Cobertura por archivo](10-detalle-cobertura.jpg) | Quedan 10 líneas sin cubrir, 6 en Usuario, 2 en UsuarioController y 2 en RentalPlatformApplication. |
| [11 · Historial de incidencias](11-historial.jpg) | El servidor muestra análisis del 18/11, 09/12 y 12/12. Las dos últimas mediciones mantienen 14 incidencias. |
| [12 · Evolución de cobertura](12-evolucion-cobertura.jpg) | El 12/12 aparecen las líneas cubiertas tras importar el XML. |

JaCoCo contabilizó 129 de 139 líneas (92,81 %), 56 de 56 ramas (100 %)
y 589 de 612 instrucciones (96,24 %). El 94,9 % global de Sonar es coherente
con combinar líneas y condiciones: (129 + 56) / (139 + 56) = 94,87 %.
El salto desde el 0 % refleja que Sonar ya recibe la cobertura. Entre ambas
mediciones también se integraron pruebas, por lo que la diferencia no permite
aislar el efecto de una prueba concreta.

El escaneo terminó correctamente. El Quality Gate falla por las 6 incidencias
en código nuevo (máximo 0), 1 bug global (máximo 0) y 13 problemas de
mantenibilidad (máximo 10). Las seis incidencias nuevas forman parte del total.

Para la [issue #46](https://github.com/albertojramosf06-source/ForjaBiteCompany/issues/46)
y la [PR #47](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/47),
usar esta ejecución como referencia previa al mantenimiento. Tras el cambio,
comparar la complejidad de `UsuarioService.registrar()` con los 20 puntos
documentados en #45 (objetivo ≤ 15), repetir la regresión y registrar el
commit, la cobertura y las incidencias resultantes.
