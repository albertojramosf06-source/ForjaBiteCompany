# AI-02 — Hito 2 · Pruebas y verificación con IA agéntica

Ingeniería del Software II · Laboratorio 2026-2027.
Cierre documental del Hito 2 (12/12/2026). El 09/12/2026 se integraron en `main` el plan inicial y las pruebas de #41 mediante la [PR #42](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/42) (`e71ed9b`) y la ampliación de #43 con JaCoCo mediante la [PR #44](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/44) (`edb89fe`).

## 1. Identificación

- Equipo: ForjaBiteCompany (Jorge Martín Sánchez, Alberto José Ramos Fernández,
  Alejandro Jiménez García-Oliva, Diego López Barriocanal y Carlos Ramos Cabañas).
- Repositorio: https://github.com/albertojramosf06-source/ForjaBiteCompany
- Issue: [#43](https://github.com/albertojramosf06-source/ForjaBiteCompany/issues/43).
- PR: [#44](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/44),
  basada en la rama de [#42](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/42).
- Rama: `test/43-hito2-pruebas-ia`; punto de partida `7396ecbb7011cd27df6d6ac6623239862ad4f5ea`.
- Criterio: CP-32, relacionado con CP-31 del TEST_PLAN: mínimo de contraseña de 8 caracteres.
- Responsable asignado en GitHub: Carlos (Raamoos). No se cambia su asignación.
- Contribuciones confirmadas: Carlos preparó la issue, la rama y la skill S6;
  Jorge revisó y aceptó el caso, la propuesta inicial y su ampliación;
  Codex propuso el caso y la prueba, implementó la ampliación autorizada y ejecutó
  las comprobaciones. No se atribuye esta revisión a los demás integrantes.

## 2. Diseño humano previo

### Procedencia y decisión

El compañero facilitó siete preguntas de diseño. Codex propuso seleccionar
CP-32 y explicó que las pruebas existentes usan `corta` (5), 8, 72 y 73 caracteres,
pero no 7 y 9. Jorge confirmó: «Si representan mi decisión» antes de pedir la
propuesta de código. Este diseño fue asistido por IA; no se presenta como un
diagnóstico elaborado sin ayuda. La ficha se escribe después de esa conversación,
no se simula un documento previo existente.

- Situación: escenarios independientes con H2 de prueba vacía; email
  `ana@example.com`, nombre `Ana`, apellidos `García`, DNI `12345678Z`, país `ES`.
- Contraseñas: `abcdefg` (7), `abcdefgh` (8) y `abcdefghi` (9).
- Resultado: 7 se rechaza con `La contraseña debe tener entre 8 y 72 caracteres.`
  y ninguna fila; 8 y 9 se aceptan y permiten recuperar el usuario guardado.
- Tipo: límite, con un caso inválido y dos válidos. ASCII evita mezclar el mínimo
  con el máximo de 72 bytes de BCrypt.
- Defecto candidato: cambiar `contrasena.length() < 8` por `< 7` admitiría 7.
- Aserciones: excepción, mensaje exacto y cero filas para 7; id, recuperación,
  email, rol y una fila para 8 y 9.

### Contexto proporcionado al agente

Se leyeron repositorio, AGENTS con skill S6, #43, TEST_PLAN, UsuarioService y
UsuarioServiceTests. Herramienta: Codex.

Prompt / resumen fiel: Jorge pidió ayuda con las siete preguntas de #43 y eligió
Codex; aceptó el caso propuesto y pidió continuar. Tras recibir el código inicial,
confirmó que se aceptaba como punto de partida y se ampliaba con 8 y 9.

## 3. Propuesta inicial de la IA

### Prueba propuesta

Clase `UsuarioServiceTests`, método
`rechazarContrasenaDeSieteCaracteresSinGuardarUsuario`:

```java
@Test
void rechazarContrasenaDeSieteCaracteresSinGuardarUsuario() {
    String contrasena = "abcdefg";
    IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.registrarUsuario(
                    "ana@example.com", "Ana", "García",
                    "DNI", "ES", "12345678Z", contrasena));
    assertEquals("La contraseña debe tener entre 8 y 72 caracteres.", error.getMessage());
    assertEquals(0, usuarioRepository.count());
}
```

Prueba de integración: reutiliza Spring y H2, no es una prueba unitaria aislada.
La transacción de cada test se revierte, manteniendo escenarios independientes.

### Valoración inicial

Protección parcial del diseño: datos válidos salvo la contraseña, aserciones
significativas, pero únicamente el lado inválido. El propio agente señaló esa
carencia y Jorge aceptó ampliarla; no se atribuye su descubrimiento independiente
a Jorge. Podría pasar si se rechazaran indebidamente las contraseñas de 8 o 9.

## 4. Revisión humana y mejora

- Carencia: faltaban los valores 8 y 9 del diseño aceptado.
- Decisión: modificada. Jorge respondió «SI» a aceptar el punto de partida y
  ampliarlo, y autorizó así la implementación; el código lo escribió Codex.
- Cambio: añadir `aceptarContrasenaDeOchoCaracteresYRecuperarUsuario` y
  `aceptarContrasenaDeNueveCaracteresYRecuperarUsuario`.
- Motivo: comprobar ambos lados inmediatos del mínimo con valores 7, 8 y 9,
  manteniendo cada escenario separado y las pruebas anteriores intactas.
- Defectos protegidos: `< 7` admite 7 indebidamente; `<= 8` rechazaría 8.
  Codex comprobó el primero el 08/12; el segundo lo comprobó Alberto el 09/12 (§5).
- Aportación humana (Alberto José Ramos Fernández, 09/12/2026, en la revisión de
  la PR #44): la ficha afirmaba que las pruebas protegen también el defecto
  `<= 8`, pero solo se había comprobado `< 7`. Se introdujo a mano `<= 8` en
  `UsuarioService`, se confirmó que `aceptarContrasenaDeOchoCaracteresYRecuperarUsuario`
  lo detecta y se restauró el código.
- Riesgo: coste adicional pequeño de integración/BCrypt. No cambia producción,
  dependencias ni reglas de contraseña.

## 5. Verificación de la prueba

### Ejecución reproducible

```powershell
.\mvnw.cmd test "-Dtest=UsuarioServiceTests#rechazarContrasenaDeSieteCaracteresSinGuardarUsuario+aceptarContrasenaDeOchoCaracteresYRecuperarUsuario+aceptarContrasenaDeNueveCaracteresYRecuperarUsuario"
.\mvnw.cmd test "-Dtest=UsuarioServiceTests#rechazarContrasenaDeSieteCaracteresSinGuardarUsuario"
.\mvnw.cmd clean verify
```

El segundo comando se ejecutó con el defecto temporal; no se deja ese defecto.
Resultados reales de Codex el 08/12/2026:

| Etapa | Resultado |
|---|---|
| Verde inicial, tres pruebas | BUILD SUCCESS; 3 pruebas, 0 fallos, errores u omitidas |
| Rojo, `< 8` cambiado temporalmente a `< 7` | BUILD FAILURE; 1 prueba, 1 fallo, 0 errores; se esperaba IllegalArgumentException y no se lanzó ninguna |
| Verde final, servicio restaurado | clean verify: BUILD SUCCESS; 58 pruebas, 0 fallos, errores u omitidas (08/12/2026 09:52, Europe/Madrid) |
| Verde humano inicial (09/12/2026 14:03) | `clean verify` en `test/43-hito2-pruebas-ia` (43b4405): BUILD SUCCESS; 58 pruebas, 0 fallos, errores u omitidas |
| Rojo humano, `< 8` cambiado temporalmente a `<= 8` (09/12/2026 14:15) | `.\mvnw.cmd test "-Dtest=UsuarioServiceTests#aceptarContrasenaDeOchoCaracteresYRecuperarUsuario"`: BUILD FAILURE; 1 prueba, 0 fallos, 1 error: IllegalArgumentException "La contraseña debe tener entre 8 y 72 caracteres." en `UsuarioService.java:63`. Termina en error y no en fallo porque el test no espera excepción, pero detecta el defecto por la causa correcta |
| Verde humano final (09/12/2026 14:17) | Código restaurado con `git restore` y `git status` limpio; `clean verify`: BUILD SUCCESS; 58 pruebas, 0 fallos, errores u omitidas |

El fallo rojo demuestra que la prueba detecta la aceptación indebida de 7;
no es un error de compilación o de infraestructura. Se restauró el archivo de
producción byte a byte y se comprobó `git diff --exit-code -- src/main`.

Evidencia mínima: propuesta en §3; carencia y ampliación en §4; comandos y
resultados en esta sección. Logs locales en `tmp/hito43-verde-inicial.log`,
`tmp/hito43-rojo.log` y `tmp/hito43-verde-final.log`; no están versionados.
Las ejecuciones del 08/12 las realizó Codex. Las del 09/12 las realizó Alberto
José Ramos Fernández en su equipo; la salida de consola está adjunta en la PR #44.

## 6. Verificación automatizada y cobertura · S7

- **Responsable de S7:** Alejandro.
- **Fecha:** 09/12/2026.
- **Rama:** `test/43-hito2-pruebas-ia`.

### Verificación automatizada

- [x] Pruebas ejecutadas correctamente mediante Maven.
- [x] Build completo reproducible.
- [x] Informes Surefire generados.
- [x] Informe de cobertura JaCoCo generado.
- [x] Cobertura interpretada.
- [x] Carencia detectada y nueva prueba implementada.
- [x] TEST_PLAN actualizado.
- [x] Skill S7 - Software verification añadida a AGENTS.md.

### Evidencia de verificación S7

- **Resultado inicial:** 58 pruebas correctas.
- **Cobertura inicial:** 96 % de instrucciones y 98 % de ramas.
- **Zona revisada:** UsuarioService, método iniciarSesion.
- **Carencia detectada:** No se comprobaba el rechazo de contraseñas superiores a 72 bytes durante el inicio de sesión.
- **Decisión tomada:** Añadir una prueba de integración correspondiente al caso CP-33.
- **Resultado final:** 59 pruebas, 0 fallos, 0 errores y 0 omitidas. BUILD SUCCESS.
- **Cobertura final:** 96 % de instrucciones y 100 % de ramas.
- **Actualización del TEST_PLAN:** Caso CP-33, prueba implementada, resultados de ejecución y decisión sobre cobertura.
- **Evidencias:** [Capturas finales de Maven y JaCoCo en la PR #44](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/44#issuecomment-7561613637).

### Decisiones tomadas

Se ha añadido una prueba para comprobar una condición relevante del inicio de sesión detectada mediante JaCoCo, sin modificar el código de producción.

Se ha utilizado ChatGPT como apoyo para interpretar la cobertura, proponer la prueba y preparar la documentación. Alejandro ha aplicado los cambios, ejecutado las comprobaciones y realizado los commits.

El 100 % de cobertura de ramas no garantiza la ausencia de defectos. Quedan pendientes otras mejoras de las pruebas.

Estos resultados corresponden a la ejecución local previa a la integración de #44.

### Revisión y mejora humana de CP-33

- **Revisor:** Alberto José Ramos Fernández, 09/12/2026, en la revisión de la PR #44.
- **Hallazgo:** con el defecto deliberado `> 72` → `> 73` en `iniciarSesion`, la versión original de CP-33 seguía en verde (19:26:46), porque la contraseña de 73 caracteres tampoco era la registrada.
- **Mejora:** CP-33 se reforzó (commit `79a8aa9`): registro con 72 caracteres válidos e inicio de sesión con esa misma contraseña más un carácter.
- **Verificación:** con el mismo defecto la prueba falla (19:40:25, no se lanza la excepción esperada porque el inicio de sesión se acepta); con el código restaurado, `clean verify` da 59 pruebas, 0 fallos, 0 errores, BUILD SUCCESS (19:41:28).
- **Asistencia de IA:** Claude propuso la prueba reforzada; Alberto decidió aplicarla, introdujo el defecto, ejecutó las comprobaciones y revisó el resultado. Detalle en TEST_PLAN §10.3.

## 7. Evidencias

| Evidencia | Referencia |
|---|---|
| Propuesta y decisión | Conversación de Jorge con Codex del 08/12/2026, resumida fielmente en §2–§4 |
| Pruebas implementadas | [UsuarioServiceTests](../../src/test/java/es/uclm/rental_platform/service/UsuarioServiceTests.java) |
| Diseño y trazabilidad | [TEST_PLAN](../testing/TEST_PLAN.md), CP-32 |
| Ejecución y defecto deliberado | §5; informes regenerables en target/surefire-reports |
| Declaración de asistencia | [AI_USAGE](../../AI_USAGE.md) |
| Verificación S7 | Maven y Surefire: 59 pruebas, 0 fallos y 0 errores |
| JaCoCo antes de la mejora | 96 % de instrucciones y 98 % de ramas |
| JaCoCo después de la mejora | 96 % de instrucciones y 100 % de ramas |
| Nueva prueba CP-33 | Commit 0864f79, realizado por Alejandro |
| Evidencias S7 | [Capturas finales de Maven y JaCoCo en la PR #44](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/44#issuecomment-7561613637) |

## 8. Conclusión y defensa

La IA propuso una prueba de rechazo de 7 caracteres. Jorge aceptó ampliar la
propuesta con 8 y 9 después de revisar su limitación. Codex implementó y verificó
los cambios autorizados. Se protege el mínimo y la persistencia esperada, sin
atribuir autenticidad a datos personales ni ampliar requisitos.

Durante S7, Alejandro ha configurado JaCoCo, ejecutado las pruebas con Maven y analizado la cobertura con asistencia de ChatGPT.

Se ha detectado una condición sin cubrir en el inicio de sesión y se ha añadido la prueba CP-33. El resultado final es de 59 pruebas correctas, un 96 % de cobertura de instrucciones y un 100 % de cobertura de ramas.

También se ha actualizado el TEST_PLAN y añadido la skill Software verification en AGENTS.md.

El 12/12/2026 se ejecutó `.\mvnw.cmd clean verify` sobre `main` en `edb89fe`. Las 59 pruebas pasaron sin fallos, errores ni omisiones. JaCoCo registró 56 de 56 ramas cubiertas. La comprobación de la cobertura importada en Sonar corresponde a S8.

Regla final: la IA propone y ejecuta comprobaciones; el equipo comprende,
revisa, decide y conserva la responsabilidad sobre lo entregado.
