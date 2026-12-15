# Revisión del 15 de diciembre de 2026

El panel compartido mostró a las 23:25 un Gate fallido para el análisis de la copia local de d38cbe1. Había 97 incidencias globales, 58 en código nuevo, incluidas 20 bloqueantes. Cobertura global del 97,3 % y nueva del 98,3 %. Duplicación del 1,5 % global y del 0,6 % nuevo. Las 26 líneas duplicadas correspondían a UsuarioController.

## Ajustes locales posteriores al análisis

Codex separó las instrucciones de 33 métodos, alineó la recuperación de datos del formulario, ordenó el campo estático de BCrypt y centralizó el mensaje de validación de reservas. El registro de ambos roles comparte ahora los métodos de error. Se conserva la causa original para identificar el tipo de error de integridad sin imprimir valores de la base de datos.

La regla java:S1451 del perfil Software&Solutions muestra headerFormat vacío e isRegularExpression falso. El analizador Java instalado divide el formato en líneas y las compara literalmente. Se dejó la primera línea vacía antes del comentario del proyecto. Es un ajuste específico de esta versión del analizador. No atribuye derechos ni establece una licencia. Debe comprobarse en Sonar.

La PR #76 de la #57 queda fuera. De las 58 incidencias nuevas, siete afectaban a nombres de métodos de UsuarioServiceTests. También se conserva la decisión sobre contextLoads del plan de pruebas.

## Comprobaciones

Con Java 17 y Maven Wrapper en copia aislada, `mvnw.cmd -o clean verify` terminó el 15/12 a las 23:31 con BUILD SUCCESS. Surefire registró 163 pruebas, 0 fallos, 0 errores y 0 omitidas. JaCoCo registró 499 de 512 líneas y 179 de 184 ramas. Se comparó el contenido de src con la copia probada.

Una comprobación local adicional simuló un fallo de integridad al registrar un propietario. Se verificaron la vista, el rol, el correo, el mensaje, la ausencia de contraseña en el modelo y la ausencia de confirmación de éxito. No forma parte de las 163 pruebas. Falta medir los resultados de esta revisión en SonarQube.
