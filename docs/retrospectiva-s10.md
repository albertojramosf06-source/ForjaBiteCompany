# Retrospectiva de ForjaBiteCompany · S10

**Borrador del 14/12/2026 para discutir en equipo.** Referencia de partida
[`ffe1a8a`](https://github.com/albertojramosf06-source/ForjaBiteCompany/commit/ffe1a8a).
Las propuestas de mejora están pendientes de acuerdo. La fecha corresponde
a la preparación del documento.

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
  y sin aprobación formal del cambio en GitHub. Propuesta para el equipo:
  pedir una nueva revisión del último commit y registrar la decisión antes del merge.
- **Aceptar la primera propuesta de IA sin probar sus límites.** Para CP-32,
  Codex propuso inicialmente el rechazo de 7 caracteres. Jorge aceptó ampliar
  el caso a 8 y 9. Esas dos entradas también comprueban que se puede recuperar
  el usuario creado. [Decisión y pruebas de CP-32](ai/AI-02-hito-pruebas-verificacion.md)
- **Confundir el cierre de una incidencia con el resultado global.** Tras el
  mantenimiento, la cobertura siguió en el 94,9 % y el Quality Gate siguió
  fallando por 6 incidencias nuevas, 1 bug y 13 problemas de mantenibilidad.
  Queda por decidir cuándo revisar la expresión regular del correo. El servicio
  limita la entrada a 255 caracteres y Sonar mantiene abierto el aviso.
  [Panel posterior](https://github.com/albertojramosf06-source/ForjaBiteCompany/blob/b8faecd02843c54ce12875640d301ae8b31486ac/docs/quality/evidencias/hito3/01-overview.jpg) · [Plan de Calidad](quality/QUALITY_PLAN.md)

## Reparto y conversación del equipo

Estas contribuciones sirven para iniciar la conversación. Cada integrante puede
corregir el reparto y añadir qué aprendió o qué haría de otra forma.

| Integrante | Ejemplo documentado | Pregunta para la reunión |
|---|---|---|
| Jorge | [Conexión de JaCoCo y Sonar](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/49) | ¿Qué señal habría permitido detectar antes que faltaba importar la cobertura? |
| Carlos | [Plan y revisión de las pruebas](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/42) | ¿Qué comprobación del plan habría ahorrado más trabajo de revisión? |
| Alejandro | [Auditoría desde un clon limpio](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/51) | ¿Qué paso de la recuperación dependió de conocer previamente el proyecto? |
| Diego | [Refactorización del registro](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/47) | ¿Qué riesgo hizo preferible extraer la validación del documento? |
| Alberto | [Revisión de CP-33 y del Hito 2](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/44) | ¿Qué dato permitió descubrir que CP-33 pasaba por una razón equivocada? |

## Propuestas para la reunión

Cada integrante puede contestar en la PR con un ejemplo de algo que repetiría
y un cambio que probaría en la siguiente iteración. Al cerrar la reunión,
registrar la fecha, los participantes y la decisión sobre cada propuesta.

| Propuesta | Motivo | Cómo comprobar el acuerdo | Decisión y responsable |
|---|---|---|---|
| Mantener la prueba con un defecto deliberado en las validaciones de límites. | CP-33 pasaba por dos motivos posibles. | Adjuntar el fallo esperado con el defecto y el resultado tras restaurar el código. | Por acordar |
| Revisar el último commit antes de integrar una PR con observaciones. | En #47 quedaron dudas sobre la revisión del cambio final. | Enlazar la revisión que confirma cómo se resolvió cada observación. | Por acordar |
| Priorizar la revisión de la expresión regular del correo. | El límite de 255 caracteres acota el riesgo y Sonar sigue señalando la repetición. | Si se aborda, probar direcciones válidas, inválidas y largas y repetir Sonar. Si se aplaza, registrar el motivo y la fecha de revisión. | Por acordar |

**Uso de IA.** A petición de Jorge, Codex preparó este borrador a partir de
las evidencias del repositorio y las diapositivas 14 y 15 de S10. Las
preguntas y propuestas quedan abiertas a la revisión del equipo.
