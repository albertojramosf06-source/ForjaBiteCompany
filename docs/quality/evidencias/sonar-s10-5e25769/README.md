# SonarQube antes de la intervención de cierre

Lectura del [panel del equipo](http://172.20.48.132:9000/dashboard?id=ForjaByte-Company) del 15/12/2026 a las 19:01. Rama `main`, [5e25769](https://github.com/albertojramosf06-source/ForjaBiteCompany/commit/5e25769), SonarQube 10.4.1.
[Informe enviado por Maven](http://172.20.48.132:9000/api/ce/task?id=96c104b6-707b-46f9-ba42-cc1e9aae7355). Los enlaces requieren acceso al servidor y el panel cambia con cada análisis. Esta tabla transcribe las medidas observadas antes de editar.

| Condición de PlayTime-Code-Gate | Valor | Máximo |
|---|---:|---:|
| Incidencias nuevas desde el 18/11 | 27 | 0 |
| Bugs globales | 1 | 0 |
| Code smells globales | 39 | 5 |

Resultado **Failed**. Las 27 incidencias nuevas están incluidas en las 40 globales. El historial indica 13 reglas nuevas de Perfil_AlquilaYa. El máximo de smells mostrado ahora es 5 frente a los 10 registrados en S9. Hay que tener en cuenta esta diferencia al comparar los análisis.

- 150 pruebas correctas. Cobertura global en Sonar del 97,2 % y del 98,4 % en código nuevo. JaCoCo registra 456/469 líneas y 161/166 ramas cubiertas. Sonar muestra las mismas 13 líneas y 5 condiciones sin cubrir.
- Duplicación del 0,0 %, sin vulnerabilidades ni puntos críticos de seguridad. Seguridad A, fiabilidad C y mantenibilidad A.
- Deuda de mantenibilidad de 4 h, de las que 2 h 50 min corresponden al código nuevo. Otros 20 min para el bug. Son estimaciones de Sonar.
- [Bug de fiabilidad](http://172.20.48.132:9000/project/issues?issueStatuses=OPEN%2CCONFIRMED&open=467e7698-46ea-4071-ae32-ed03df0e8899&id=ForjaByte-Company). Tras la #65, registrar el error de longitud no evita ejecutar la expresión del correo.

## Inventario por archivo

Líneas referidas a 5e25769. Una línea puede contener más de una incidencia.

| Clase | Total | Observación |
|---|---:|---|
| Propiedad | 1 | Importación global (3) |
| Usuario | 1 | Constructor con ocho parámetros (50) |
| PropiedadService | 6 | Comentario interpretado como tarea (34), límites (76–78), dos clases de dígitos (85) |
| ReservaService | 2 | Estado repetido (62) y longitud de fecha (133) |
| UsuarioService | 15 | S5998 y S5843 (19), ocho parámetros (45), límites y DNI (64–68, 72, 96–98, 126) |
| DeseoController | 1 | Respuesta de error en controlador MVC (17) |
| PropiedadController | 2 | Importación global (8) y respuesta de error (14) |
| ReservaController | 4 | Respuesta de error (19) y literales repetidos (42, 47, 53) |
| UsuarioController | 2 | Literales de vista y error (44, 61) |
| RentalPlatformApplicationTests | 1 | Prueba de contexto (10), alcance de #57 |
| UsuarioServiceTests | 5 | Lambdas en assertThrows (108, 110, 116, 118, 359), alcance de #57 |

Después de la intervención se debe volver a ejecutar el análisis con el mismo perfil y comprobar las reglas abiertas. La compilación local no acredita el resultado del Gate.

## Comprobación local de la intervención · 676f072

El correo se valida por segmentos, conservando el límite de 64 caracteres antes de la arroba y de 63 por etiqueta del dominio. Si el total supera 255, el registro omite el patrón y la consulta de duplicados del correo, y mantiene el resto de avisos del formulario. Se agruparon los datos del documento sin cambiar las columnas de JPA. Los tres controladores siguen sirviendo vistas y devuelven un cuerpo de texto con estado 403 para accesos denegados.

[Extracto de Maven](verificacion.txt) del 15/12/2026 en una copia aislada de las fuentes, con Java 17 y H2. Se conservaron las 150 pruebas previas. Los 13 casos de RegistroCorreoTests cubren límites de 254 y 255 caracteres, normalización, formatos inválidos y una entrada muy larga con DNI incorrecto. Total de 163 pruebas sin fallos, errores ni omisiones. JaCoCo registró 475/488 líneas (97,34 %) y 179/184 ramas (97,28 %).

Se comprobó por HTTP el registro de ambos roles, errores simultáneos, publicación, búsqueda y disponibilidad, reservas, pagos y devoluciones simulados, deseos y conservación de los mensajes 403. No se realizó una revisión visual ni un nuevo análisis remoto de esta rama. Las seis incidencias de pruebas de la #57 quedan fuera. Aunque se resolvieran todas las demás, seis code smells superarían el máximo de cinco.
