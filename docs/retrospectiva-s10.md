# Retrospectiva de ForjaBiteCompany · S10

**Reunión del 14 de diciembre de 2026, hacia las 20:00.**

Asistieron los cinco integrantes del equipo: Jorge Martín Sánchez, Alberto José Ramos Fernández, Alejandro Jiménez García-Oliva, Diego López Barriocanal y Carlos Ramos Cabañas.

El equipo acordó mantener las pruebas con defectos deliberados, revisar la última corrección antes de integrar una PR y aplazar la revisión de la expresión regular del correo hasta la próxima iteración.

El documento inicial tomó como referencia el commit [`ffe1a8a`](https://github.com/albertojramosf06-source/ForjaBiteCompany/commit/ffe1a8a). La actualización del 15/12/2026 recoge los acuerdos y las aportaciones escritas en GitHub hasta esa fecha.

## Mantener

**Comprobar el flujo completo.** En el Hito 1, recuperar el usuario desde H2
permitió verificar que el registro guardaba los datos antes de dar por buena
la pantalla de confirmación. En la auditoría de S10 se comprobó también el
inicio de sesión con credenciales correctas e incorrectas.
[AI-01](ai/AI-01-hito-funcional.md) · [Capturas de la auditoría](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/51#issuecomment-7679503353)

**Introducir un defecto temporal para evaluar una prueba.** Al cambiar el límite
de la contraseña de `> 72` a `> 73` bytes, CP-33 seguía pasando. La contraseña
usada en la prueba también era distinta de la registrada. Alberto detectó esa
ambigüedad. La prueba reforzada registra 72 caracteres ASCII e intenta iniciar
sesión con los mismos 72 más uno. Falló con el defecto y volvió a pasar al
restaurar el código. Es una comprobación que merece repetirse al probar límites.
[AI-02, revisión de CP-33](ai/AI-02-hito-pruebas-verificacion.md)

**Acotar el mantenimiento.** En el Hito 3 se valoró rediseñar los datos del
registro mediante objetos de valor. Diego eligió extraer la validación del
documento a un método privado. El cambio preservó la asignación de `ES` al DNI
y la normalización del país del pasaporte. Pasaron las 59 pruebas y Sonar
marcó como resuelta la incidencia de complejidad de `registrar()`.
[Cambio de código](https://github.com/albertojramosf06-source/ForjaBiteCompany/commit/68d17da) · [Evidencia de S3776](https://github.com/albertojramosf06-source/ForjaBiteCompany/blob/b8faecd02843c54ce12875640d301ae8b31486ac/docs/quality/evidencias/hito3/02-s3776-cerrada.jpg)

## Mejorar

| Observación | Propuesta para el siguiente incremento | Cómo comprobarla |
|---|---|---|
| Sonar mostraba un 0 % antes de importar el XML de JaCoCo. La medición del 12/12 registró un 94,9 % global. | Verificar la importación antes de elegir la línea base. | Guardar fecha, commit, mensaje de importación y vista de cobertura global. |
| Tras integrar las pruebas, el plan todavía indicaba 55 como última ejecución y 59 en el resumen. | Actualizar el plan junto con el cambio y conservar los resultados anteriores con su fecha. | Contrastar el resumen y la última ejecución con Surefire al revisar la PR. |
| La auditoría se hizo en una copia limpia. En el equipo de Jorge, ejecutar el JAR con el Java predeterminado seleccionó Java 8 y falló. Con Java 17 arrancó en el puerto 8080. | Ensayar la demo en el ordenador que se utilizará en la defensa. | Comprobar `java -version` y `.\mvnw.cmd -version`, arrancar la aplicación y probar un alta y un error. |

[Importación en Sonar](quality/evidencias/sonar-s8/README.md) · [Revisión del plan de pruebas](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/48) · [Requisitos y ejecución](../README.md)

## Evitar

- **Integrar con la revisión a medias.** En la [PR #47](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/47)
  se había aprobado el plan técnico. La PR se integró con observaciones de Carlos
  y sin aprobación formal del cambio en GitHub. Para evitar que se repita, acordamos
  pedir una nueva revisión del último commit y registrar la decisión antes del merge.
- **Aceptar la primera propuesta de IA sin probar sus límites.** Para CP-32,
  Codex propuso inicialmente el rechazo de 7 caracteres. Jorge aceptó ampliar
  el caso a 8 y 9. Esas dos entradas también comprueban que se puede recuperar
  el usuario creado. [Decisión y pruebas de CP-32](ai/AI-02-hito-pruebas-verificacion.md)
- **Confundir el cierre de una incidencia con el resultado global.** Tras el
  mantenimiento, la cobertura siguió en el 94,9 % y el Quality Gate siguió
  fallando por 6 incidencias nuevas, 1 bug y 13 problemas de mantenibilidad.
  La revisión del patrón del correo se aplaza a la próxima iteración. El servicio
  limita la entrada a 255 caracteres y Sonar mantiene abierto el aviso.
  [Panel posterior](https://github.com/albertojramosf06-source/ForjaBiteCompany/blob/b8faecd02843c54ce12875640d301ae8b31486ac/docs/quality/evidencias/hito3/01-overview.jpg) · [Plan de Calidad](quality/QUALITY_PLAN.md)

## Aportaciones del equipo

Los cinco integrantes han participado en la [conversación de la PR #53](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/53). La tabla resume los comentarios publicados antes y después de la reunión.

| Integrante | Aportación | Evidencia |
|---|---|---|
| Jorge | Comparar JaCoCo con Sonar y comprobar que el XML importado corresponde al mismo commit. | [Comentario de Jorge](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/53#issuecomment-7731805151) · [PR #49](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/49) |
| Carlos | Antes de pedir revisión, contrastar las cifras y el commit de los documentos y comprobar que la rama está actualizada. Repetir las pruebas con defectos deliberados. | [Documentación](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/53#issuecomment-7694922325) · [Pruebas](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/53#issuecomment-7730937043) · [PR #42](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/42) |
| Alejandro | Repetir la auditoría desde un clon limpio y documentar cómo acceder a Sonar, consultar las métricas y guardar evidencias. | [Comentario de Alejandro](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/53#issuecomment-7710027028) · [PR #51](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/51) |
| Diego | Mantener los cambios pequeños, probar antes y después y comprobar las evidencias antes de integrar. | [Comentario de Diego](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/53#issuecomment-7710252773) · [PR #47](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/47) |
| Alberto | Introducir un defecto permitió descubrir que CP-33 pasaba por una contraseña incorrecta aunque se hubiese roto el límite de longitud. | [Comentario de Alberto](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/53#issuecomment-7711305421) · [PR #44](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/44) |

## Acuerdos y responsables

| Acción | Decisión | Responsables |
|---|---|---|
| 1. Comprobar las pruebas de límites con un defecto deliberado. | Aceptada | Carlos y Alberto |
| 2. Revisar el último commit de las PR que hayan recibido observaciones. | Aceptada | Todo el equipo |
| 3. Revisar la expresión regular del correo. | Aplazada en un primer momento; hecha al final en la #79 | Diego y Jorge |

### Seguimiento de los acuerdos

1. **Pruebas de límites.** Carlos y Alberto repetirán la comprobación de CP-33 en los casos de límite relevantes. Cambiarán temporalmente la condición, comprobarán que la prueba detecta el defecto y restaurarán el código. Adjuntarán a la PR el fallo esperado y el resultado tras restaurar la condición.
2. **Revisión del último commit.** Quien haya corregido una PR indicará qué commit responde a las observaciones. Otro integrante comprobará esa versión antes de integrarla y dejará constancia de la revisión en GitHub.
3. **Validación del correo.** Cambiar el patrón justo antes de la entrega podría alterar qué direcciones acepta la aplicación. El límite de 255 caracteres acota el riesgo y el aviso de Sonar sigue abierto. En la próxima iteración, Diego y Jorge revisarán la expresión, probarán direcciones válidas, inválidas y largas y repetirán el análisis de Sonar tras el cambio.


**Actualización del 16/12/2026.** Jorge hizo el cambio en la #79. El correo se valida por partes y se añadieron 13 casos con direcciones válidas, inválidas y largas. Las pruebas anteriores siguen pasando. Falta repetir el análisis de Sonar.

**Uso de IA.** A petición de Jorge, Codex preparó el documento a partir de las evidencias del repositorio y las diapositivas 14 y 15 de S10. El 15/12 resumió las aportaciones de la PR #53 e incorporó la fecha, los asistentes, las decisiones y el reparto confirmados por Jorge.
