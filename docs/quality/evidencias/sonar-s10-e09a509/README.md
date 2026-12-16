# SonarQube del 15 de diciembre de 2026 a las 23:40 CET

Transcripción del [panel del equipo](http://172.20.48.132:9000/dashboard?id=ForjaByte-Company) tras analizar la rama local en `e09a509`. El panel se actualiza con cada ejecución y muestra main en Community Edition. La actividad registra el paso del perfil Java Software&Solutions a Perfil_AlquilaYa. Por ello, las cifras no miden por sí solas el efecto de los cambios desde [las 23:25](../sonar-s10-d38cbe1/README.md).

**Quality Gate fallido** por una condición. Se exigían cero incidencias nuevas desde el 18 de noviembre y había 435. El filtro de código nuevo no equivale al diff de la rama. S1451 dejó de figurar en las incidencias abiertas. El cambio de perfil impide atribuirlo a la primera línea vacía de los archivos.

| Indicador | Global | Código nuevo |
|---|---:|---:|
| Incidencias de mantenibilidad | 646 | 435 |
| Esfuerzo estimado | 4 días 3 h | 2 días 5 h |
| Cobertura | 97,4 % | 98,5 % |
| Duplicación | 0 % | 0 % |

Seguridad y fiabilidad A, sin incidencias. Mantenibilidad B. Cobertura mínima nueva del 80 % y duplicación máxima nueva del 3 %.

| Regla observada | Global | Nuevas |
|---|---:|---:|
| Mensajes en aserciones | 271 | 160 |
| Posición de la llave de apertura | 230 | 184 |
| Nombres de pruebas | 36 | 7 |
| Comentarios al final de línea | 33 | 26 |
| Inferencia de tipos | 18 | 15 |
| Separación de cierre y palabras clave | 17 | 12 |
| Métodos estáticos | 9 | 7 |
| Invocaciones en pruebas de excepciones | 5 | 1 |
| Documentación de paquetes | 5 | 5 |
| Posición de declaraciones | 5 | 5 |
| Tipos de parámetros | 4 | 4 |
| Clases de caracteres | 4 | 3 |
| Reutilización de patrones | 3 | 2 |
| Copias defensivas | 2 | 2 |
| Autoconfiguración | 1 | 0 |
| Números sin constante | 1 | 1 |
| Prueba sin aserciones | 1 | 0 |
| Comentario interpretado como tarea | 1 | 1 |

## Ajustes locales posteriores

Codex preparó los cambios de estilo y documentación de paquetes, los mensajes de aserción, la reutilización de patrones y las copias defensivas del mapa de errores. Se conserva el orden del mapa para mostrar el primer aviso. Los patrones mantienen los límites y el alfabeto ASCII del registro. Los manejadores MVC siguen asociados expresamente a SecurityException.

Se mantiene la comprobación de permisos antes de acceder a los datos del alojamiento o de la solicitud, aunque haya distancia entre la declaración del usuario y su uso posterior. Se conserva LocalDate en la validación de fechas del servicio y la autoconfiguración de Spring Boot. No se identificó ningún componente concreto que se debiera excluir. Se mantiene la decisión de §7 sobre contextLoads. Quedan fuera los archivos de la PR #76 de la #57.

Los resultados de la verificación local se recogen en [el extracto de Maven y JaCoCo](verificacion-local.txt). Hace falta otra medición para evaluar el efecto sobre el Gate.
