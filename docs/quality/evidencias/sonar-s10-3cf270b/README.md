# SonarQube del 15 de diciembre de 2026, 23:11 CET

Se analizó la copia local de `codex/calidad-sonar-s10` en `3cf270b` con la clave ForjaByte-Company. Community Edition muestra estos resultados bajo main aunque esa rama de GitHub no contenía los cambios. La [tarea](http://172.20.48.132:9000/api/ce/task?id=0606b419-23f5-4efd-8da9-12363d94d416) terminó con SUCCESS, sin avisos del servidor. Identificador de análisis `35d8d3b6-72f6-4691-8717-7cf0de9222ac`. La consola mostró una excepción de JGit tras BUILD SUCCESS.

El [panel](http://172.20.48.132:9000/dashboard?id=ForjaByte-Company) es dinámico. Esta transcripción corresponde al análisis anterior al segundo ajuste de formato y manejo de errores. En el historial el perfil Java pasó de Perfil_AlquilaYa a Software&Solutions. El Gate también pasó de PlayTime-Code-Gate a Software&Solutions. La comparación con [las 19:01](../sonar-s10-5e25769/README.md) está condicionada por el cambio de reglas.

**Failed** por 297 incidencias nuevas desde el 18 de noviembre, entre ellas 20 bloqueantes. Ambos límites eran cero. Cobertura global del 97,3 % y nueva del 98,4 % (mínimo 80 %), duplicación del 0 % (máximo nuevo 3 %). Seguridad, fiabilidad y mantenibilidad A. Cero incidencias de seguridad y fiabilidad y cero puntos críticos. Esfuerzo estimado global de 2 días y 3 horas.

| Regla | Total | Nuevas |
|---|---:|---:|
| Sangría | 216 | 177 |
| Nombre de pruebas | 135 | 80 |
| Cabeceras | 22 | 20 |
| Longitud de línea | 12 | 9 |
| Preservación de excepciones | 11 | 8 |
| Instrucciones en la misma línea | 2 | 2 |
| Inyección en componentes Spring | 1 | 0 |
| Prueba sin aserciones | 1 | 0 |
| Ternario | 1 | 1 |
| Total | 401 | 297 |

## Seguimiento local

Codex preparó ajustes de producción y nombres de pruebas. Los [nombres anteriores y nuevos](nombres.tsv) permiten actualizar las referencias del TEST_PLAN después de coordinar la #76. Se dejaron intactos los archivos de esa PR y la prueba de arranque justificada en el §7. La cabecera identifica el proyecto. El perfil no mostraba un formato de licencia concreto para S1451. Queda verificar su aceptación y las demás reglas en otro análisis. No se ha modificado la configuración del servidor.
