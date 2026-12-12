AI-03 — Hito 3 · Mantenimiento de la calidad con IA agéntica
Ingeniería del Software II · Laboratorio 2026-2027

Esta ficha documenta el Hito 3 de IA agéntica, centrado en una intervención de mantenimiento de la calidad sobre código existente.

El hito parte de la línea base de calidad y las incidencias priorizadas en S8, se desarrolla principalmente durante S9 (mantenimiento, evolución y refactorización) y deja evidencias preparadas para su auditoría y cierre en S10.

El objetivo no es “poner Sonar en verde”, sino demostrar que el equipo selecciona un problema real, realiza un diagnóstico humano previo, contrasta después la propuesta del agente, aprueba conscientemente una intervención, la verifica mediante regresión y compara evidencias antes/después.

1. Identificación
- Equipo / empresa: ForjaBiteCompany
- Integrantes: Pendiente de confirmar la lista para este hito.
- Repositorio: https://github.com/albertojramosf06-source/ForjaBiteCompany
-**Rama de trabajo:** `refactor/hito3-complejidad-usuario`.
- **Commit / versión de partida:** `877f0e1e7ad6fd609839b926d96fbdf9cfc7997` (provisional hasta integrar S8 y JaCoCo).
- Problema de calidad / deuda / issue seleccionada: #46: complejidad cognitiva de 20 en UsuarioService.registrar, frente al límite de 15.
- Regla Sonar, métrica o referencia asociada, si procede: Complejidad cognitiva; identificador exacto pendiente de confirmar en Sonar.
- Quality Profile activo: Java: Perfil_AlquilaYa; XML: Sonar way.
- Quality Gate aplicado: PlayTime-Code-Gate.
- Responsable principal del Hito 3: Diego (pendiente de confirmación por el equipo).
- Participantes y contribución de cada uno: Diego: análisis preliminar S8, creación de issue #46 y localización del método. Otras contribuciones pendientes de registrar.
2. Punto de partida y selección del objetivo
Completar antes de pedir al agente una propuesta de intervención.

Evidencia de partida
- Referencia en docs/quality/QUALITY_PLAN.md: Apartados 9.5, 9.7 y 9.9 de la actualización S8, pendiente de comprobar su integración en main.
- Línea base Sonar utilizada: Análisis preliminar S8: 1 bug, 13 Code Smells, 14 incidencias, duplicación 0 %, cobertura registrada 0 % sin importación JaCoCo. Línea base definitiva pendiente.
- Fecha del análisis: 09/12/2026.
- Rama / commit analizado: Análisis inicial publicado en main de Sonar; copia local de main en la rama documental S8, commit 877f0e1e7ad6fd609839b926d96fbdf9cfc7997 según el registro de S8. Confirmar commit de la línea base definitiva.
- Quality Profile activo: Perfil_AlquilaYa (Java); Sonar way (XML).
- Reglas relevantes del Quality Profile relacionadas con el problema seleccionado: Complejidad cognitiva (20 frente a 15); ID pendiente de confirmar.
- Quality Gate aplicado: PlayTime-Code-Gate.
- Estado del Quality Gate: FAIL (análisis preliminar S8).
- Condición(es) del Quality Gate relevantes para el análisis, si procede: 6 incidencias nuevas (máximo 0), 1 bug (máximo 0), 13 Code Smells (máximo 10).
- Métrica, issue o deuda relevante: Complejidad cognitiva de 20; máximo permitido 15.
- Archivo / componente afectado: src/main/java/es/uclm/rental_platform/service/UsuarioService.java, método privado registrar, línea 40 en la versión observada.
Motivo de selección
- Qué problema se observa: Sonar detecta complejidad cognitiva de 20 en registrar, superior al límite de 15.
- Por qué es relevante para el producto:
- Por qué se prioriza ahora:
- Qué impacto puede tener si no se trata:
- Por qué su alcance es adecuado para el Hito 3:
Comprensión de Quality Profile y Quality Gate
El equipo debe identificar y comprender la configuración de calidad que se está aplicando al proyecto. No es obligatorio modificar el Quality Profile ni el Quality Gate, pero sí saber interpretar su función y justificar cualquier cambio realizado.

- Quality Profile activo: Perfil_AlquilaYa (Java); Sonar way (XML).
- Lenguaje(s) al que se aplica: Java y XML, respectivamente; la incidencia seleccionada afecta a Java.
- Reglas relevantes activas para el problema seleccionado: Complejidad cognitiva; revisar el identificador y descripción de la regla.
- ¿Se ha revisado alguna regla concreta del perfil?: Sí / No
- Regla(s) revisada(s) y motivo:
- Quality Gate aplicado: PlayTime-Code-Gate.
- Condición(es) principales del Quality Gate: Condiciones incumplidas observadas: máximo 0 incidencias nuevas, 0 bugs y 10 Code Smells. Resto de condiciones pendiente de confirmar.
- Estado del Quality Gate en la línea base: FAIL (preliminar).
- ¿Qué condición ha fallado, si procede?: Las tres condiciones anteriores.
- Interpretación del equipo:
- ¿Se ha modificado el Quality Profile o el Quality Gate?: No durante el análisis S8 realizado por Diego.
- Si se ha modificado, qué se ha cambiado y por qué: No aplica a esta ejecución.
Recordatorio: el Quality Profile define qué reglas se aplican al análisis; el Quality Gate define qué condiciones debe cumplir el resultado para considerarse aceptable. No deben modificarse únicamente para “obtener verde”.

Comprobación de que es un buen candidato
- [x] Está respaldado por una evidencia real de calidad.
- [ ] La causa puede localizarse y comprenderse.
- [ ] El cambio previsto tiene un alcance acotado.
- [ ] No exige añadir funcionalidad innecesaria.
- [ ] Requiere una decisión técnica justificable.
- [ ] Su efecto puede comprobarse mediante pruebas.
- [ ] Permite comparar evidencia de calidad antes/después.
3. Diagnóstico humano previo
Esta sección debe completarse antes de solicitar el análisis del agente.
Realizado por Alberto José Ramos Fernández el 09/12/2026. Claude explicó antes cómo se calcula la complejidad cognitiva con un ejemplo genérico (no con este método) y después pasó las notas de Alberto a esta plantilla, sin añadir causas ni soluciones.

Comprensión del problema
- Qué significa la issue / métrica / deuda: Pendiente.
- Causa probable: hay un `if` anidado dentro de otro `if`, en la parte de la validación del DNI. Recuento propio inicial: 16. Tras la explicación del agente (sección 5) se corrigió a 20, que coincide con Sonar: no se habían contado las secuencias de `||` (+1 cada una).
- Código o responsabilidades implicadas: `UsuarioService.registrar()` (líneas 40–99). El método se dedica a detectar errores: campos obligatorios vacíos o mal formulados, ya sea por tamaño o por invalidez.
- Comportamiento funcional que debe conservarse: Pendiente.
- Riesgo técnico actual: Pendiente.
- Impacto estimado en mantenibilidad / fiabilidad / seguridad / otro: Pendiente.
Alternativas consideradas por el equipo
Alternativa	Ventajas	Inconvenientes / riesgos	Verificación necesaria
Convertir campos como el DNI en objetos que tengan que cumplir sus propias reglas (que sea válido, de un tamaño determinado…), y así con todos los campos	Pendiente	Pendiente	Pendiente


Propuesta humana inicial
1. La alternativa anterior es la única que se planteó en el diagnóstico.
Alternativa preferida inicialmente: Pendiente.

Justificación: Pendiente.
4. Contexto proporcionado al agente
- [x] Repositorio abierto.
- [x] Rama correcta (código de `main`, commit `edb89fe`).
- [x] AGENTS.md y skills aplicables.
- [x] docs/quality/QUALITY_PLAN.md.
- [x] Evidencia de Sonar / issue / métrica seleccionada (complejidad cognitiva 20 frente a 15, tabla 9.5 del QUALITY_PLAN de la PR #45).
- [ ] Quality Profile activo y reglas relevantes.
- [ ] Quality Gate aplicado y condición(es) relevantes.
- [x] Código afectado y contexto necesario.
- [x] Pruebas existentes relacionadas.
- [x] Diagnóstico humano ya realizado.
Herramienta / agente: Claude.
Entorno: conversación de Claude (claude.ai) con acceso de lectura al repositorio.
Modelo, si procede: Claude Opus 5.5.
Prompt principal
Resumen fiel: una vez registrado el diagnóstico de la sección 3, Alberto preguntó al agente qué le parecía su idea y por qué su recuento daba 16 si Sonar indicaba 20. No se pidió ni se realizó ninguna modificación de código; la implementación queda pendiente de aprobación humana.

5. Análisis y propuesta del agente
Interpretación del problema
- Qué regla / problema identifica: complejidad cognitiva de `UsuarioService.registrar()` = 20, superior al máximo de 15.
- Por qué aparece según el agente: suman los `if` (+1 cada uno), los `if` anidados (+2) y las secuencias de `||` (+1 cada una, en las líneas 44–46, 58, 62 y 68–70). El bloque DNI/pasaporte (líneas 66–87) aporta 12 de los 20 puntos por el anidamiento. Las cuatro secuencias de `||` explican la diferencia entre el recuento humano (16) y Sonar (20).
- Impacto real que atribuye: mantenibilidad. El método es difícil de leer y de modificar; no se ha detectado un fallo funcional por esta causa.
- Relación con el contexto del proyecto: inquilinos y propietarios comparten este método, así que cualquier cambio afecta a los dos registros.
- Relación con QUALITY_PLAN.md: incidencia de prioridad alta en la tabla 9.5 y candidata del Hito 3 en 9.7.
- Relación con el Quality Profile y las reglas activas: no consultado.
- Relación con el Quality Gate, si procede: no consultado.
Alternativas propuestas
Alternativa propuesta por el agente	Ventajas	Riesgos / inconvenientes	Pruebas sugeridas
A. Objetos valor (`Dni`, `Email`, `Contrasena`…) que se validan al crearse (la idea de la sección 3)	Cada regla en su sitio; reutilizable (por ejemplo, en `iniciarSesion`); se prueban por separado	Alcance grande: entidad JPA, base de datos, formularios y muchos tests; puede cambiar el orden de los mensajes de error; AGENTS.md pide no cambiar la arquitectura sin decidirlo	Toda la batería existente más pruebas propias de cada objeto
B. Extraer la validación del documento (líneas 66–87) a un método privado propio	`registrar()` bajaría a unos 8 y el método nuevo quedaría en unos 12; no cambian la entidad, la base de datos ni los mensajes	El bloque del DNI asigna `paisEmisor = "ES"`: el método nuevo debe devolver ese valor o se rompe el guardado del DNI	`clean verify` con las 59 pruebas (DNI, pasaporte, país, tipo de documento y CP-06) y nuevo análisis de Sonar


Recomendación del agente
- Opción recomendada: B.
- Justificación: resuelve el problema seleccionado con un cambio acotado y sin tocar la arquitectura ni los mensajes de error.
- Archivos que propone modificar: `src/main/java/es/uclm/rental_platform/service/UsuarioService.java`.
- Pruebas / regresión que propone ejecutar: `.\mvnw.cmd clean verify` (59 pruebas) y repetir Sonar para comprobar que `registrar()` queda en 15 o menos.
6. Comparación humano–agente y decisión aprobada
Comparación de los análisis
Aspecto	Diagnóstico humano	Análisis del agente	Coincidencia / diferencia
Causa	`if` anidado en la validación del DNI; recuento inicial 16	Anidamiento del bloque DNI/pasaporte (12 de 20) y secuencias de `||`; total 20	Coinciden en el anidamiento; el humano no contaba las secuencias de `||` y corrigió su recuento a 20
Impacto	Pendiente	Mantenibilidad	Pendiente
Alternativas	Objetos valor para cada campo	A: objetos valor; B: extraer la validación del documento	Misma idea de fondo (sacar las validaciones de `registrar()`); difieren en el alcance
Riesgos	Pendiente	Alcance grande en A; `paisEmisor` en B	Pendiente
Verificación	Pendiente	59 pruebas y nuevo análisis de Sonar	Pendiente


Revisión humana de la propuesta
- [x] Coincidimos con la propuesta del agente.
- [ ] La modificamos antes de implementarla.
- [ ] La rechazamos y elegimos otra alternativa.
- [ ] Decidimos no intervenir y justificamos la deuda / posposición.
Qué se acepta: alternativa B (extraer la validación del documento a un método propio). Decisión preliminar de Alberto, pendiente de confirmar con Diego, responsable del Hito 3.

Qué se modifica o rechaza: la alternativa A (objetos valor) no se elige para este hito; se mantiene en la sección 3 como parte del diagnóstico humano.

Justificación de la decisión: Alberto considera mejor la alternativa B tras la valoración del agente, por su alcance más acotado.
Plan final aprobado
1.
2.
3.
4.
Límites de la intervención
- Qué archivos / componentes se pueden modificar:
- Qué queda fuera de alcance:
- Qué comportamiento debe permanecer inalterado:
- Qué comprobaciones son obligatorias antes de integrar:
7. Implementación o refactorización supervisada
Tipo de mantenimiento
- [ ] Preventivo.
- [ ] Perfectivo.
- [ ] Refactorización orientada a calidad interna.
- [ ] Resolución de deuda técnica documentada.
- [ ] Otro:
Cambios realizados
Archivo / componente	Cambio realizado	Motivo
		
		
		


Revisión del diff
- [ ] El cambio corresponde al problema seleccionado.
- [ ] No se ha ampliado innecesariamente el alcance.
- [ ] No se ha añadido funcionalidad no solicitada.
- [ ] El comportamiento observable esperado se mantiene.
- [ ] El equipo comprende el cambio realizado.
- [ ] No se han eliminado tests para facilitar el cambio.
- [ ] No se han debilitado aserciones o requisitos.
- [ ] No se han ocultado o suprimido issues solo para mejorar métricas.
- [ ] No aparecen archivos generados, temporales o ajenos.
Problemas o ajustes durante la implementación
Problema detectado	Decisión / corrección
	
	


8. Pruebas de regresión y verificación
Riesgo de regresión identificado
- Qué podría romperse con la intervención:
- Qué comportamiento debe protegerse:
Pruebas existentes reutilizadas
-
-
Pruebas añadidas o modificadas
Prueba	Qué protege	Motivo
		
		


Ejecución reproducible
.\mvnw.cmd test
.\mvnw.cmd clean verify
- Resultado de tests:
- Resultado del build:
- Número de tests, si procede:
- Fallos / errores:
- Observaciones:
Evidencia de no regresión
- Caso funcional relevante comprobado:
- Resultado esperado:
- Resultado obtenido:
- Qué demuestra:
9. Nuevo análisis de calidad y comparación antes/después
Ejecución de Sonar
.\mvnw.cmd clean verify sonar:sonar
Comparación
Indicador	Antes	Después	Interpretación
Issue / regla seleccionada			
Maintainability / deuda			
Cobertura			
Duplicación			
Quality Profile			
Quality Gate			
Condición(es) relevantes del Quality Gate			
Otro indicador relevante			


Consistencia de la comparación
- ¿Se ha utilizado el mismo Quality Profile antes y después?: Sí / No
- ¿Se ha utilizado el mismo Quality Gate antes y después?: Sí / No
- Si alguno ha cambiado, justificar el motivo y explicar cómo afecta a la comparación:
Resultado sobre el problema seleccionado
- [ ] Resuelto.
- [ ] Mejorado parcialmente.
- [ ] Se mantiene, pero la decisión queda justificada.
- [ ] Ha aparecido un efecto no esperado que requiere revisión.
Interpretación del cambio:  

¿La mejora de la métrica corresponde realmente a una mejora del código?: Sí / No / Parcial  

Justificación:  
La comparación debe hacerse sobre el mismo proyecto y un contexto equivalente. Si cambia la rama, el commit, el alcance analizado o cualquier condición relevante, debe explicarse.

10. Actualización de documentación y deuda técnica
docs/quality/QUALITY_PLAN.md
- [ ] Se ha actualizado la incidencia / deuda seleccionada.
- [ ] Se ha registrado la decisión adoptada.
- [ ] Se ha añadido la evidencia antes/después.
- [ ] Se ha registrado el Quality Profile y Quality Gate utilizados cuando sean relevantes.
- [ ] Se ha indicado el commit / fecha correspondiente.
- [ ] Se han actualizado responsables o acciones, si procede.
Deuda pendiente
- Qué queda pendiente después del Hito 3:
- Qué se acepta conscientemente:
- Motivo:
- Prioridad futura:
11. Evidencias
Evidencia	Captura / enlace
Línea base Sonar / evidencia inicial	
Quality Profile y reglas relevantes	
Quality Gate y condiciones relevantes	
Problema / issue / deuda seleccionada	
Diagnóstico humano previo	
Prompt y análisis del agente	
Comparación humano–agente	
Plan final aprobado	
Diff / refactorización realizada	
Pruebas de regresión	
clean verify correcto	
Sonar antes/después	
QUALITY_PLAN.md actualizado	
Pull Request / revisión	


12. Pull Request, integración y revisión
- PR:
- Issue / deuda vinculada:
- Rama origen:
- Rama destino:
- Revisor/a:
- Estado: Abierta / En revisión / Aprobada / Integrada
Revisión de la PR
- [ ] El problema de calidad está claramente identificado.
- [ ] La intervención está justificada.
- [ ] El alcance es correcto.
- [ ] El diff es comprensible y acotado.
- [ ] Las pruebas de regresión son suficientes.
- [ ] Build y tests son correctos.
- [ ] Existe evidencia Sonar antes/después.
- [ ] El Quality Profile y Quality Gate utilizados están identificados y comprendidos.
- [ ] Cualquier cambio de Quality Profile / Quality Gate está justificado y no busca únicamente mejorar métricas.
- [ ] La documentación afectada está actualizada.
- [ ] El uso de IA está declarado.
- [ ] Las decisiones humanas relevantes son trazables.
Observaciones del revisor
-
-
13. Conclusión y defensa
Conclusión
- Problema de calidad seleccionado:
- Por qué se priorizó:
- Qué diagnosticó inicialmente el equipo:
- Qué aportó el agente:
- En qué coincidieron o discreparon ambos análisis:
- Qué decisión humana fue más importante:
- Qué cambio se realizó:
- Cómo se protegió frente a regresiones:
- Qué cambió en Sonar / calidad:
- Qué Quality Profile y Quality Gate se utilizaron y cómo influyeron en el análisis:
- Qué deuda queda pendiente:
Estado final
- [ ] Problema real de calidad seleccionado y justificado.
- [ ] Diagnóstico humano realizado antes de usar IA.
- [ ] Análisis agéntico documentado.
- [ ] Comparación humano–agente realizada.
- [ ] Plan aprobado explícitamente.
- [ ] Cambio / refactorización revisado.
- [ ] Pruebas de regresión ejecutadas.
- [ ] Build completo correcto.
- [ ] Sonar ejecutado antes y después.
- [ ] Quality Profile identificado y reglas relevantes comprendidas.
- [ ] Quality Gate identificado e interpretado correctamente.
- [ ] Cualquier cambio de Quality Profile / Quality Gate está justificado.
- [ ] Resultado interpretado, no solo capturado.
- [ ] QUALITY_PLAN.md actualizado.
- [ ] Evidencias completadas.
- [ ] PR revisable / integrada según corresponda.
Resumen breve para defensa
Problema seleccionado:
Evidencia inicial:
Diagnóstico humano:
Qué propuso el agente:
Qué aceptó / modificó / rechazó el equipo:
Cambio realizado:
Regresión ejecutada:
Resultado Sonar antes/después:
Quality Profile / Quality Gate utilizados:
Conclusión:
Regla final
La IA puede analizar y proponer una intervención de mantenimiento, e incluso implementarla tras aprobación, pero no puede decidir por sí sola qué problema merece ser corregido ni validar su propio resultado.

El equipo debe seleccionar, diagnosticar, comparar, aprobar, verificar y justificar la intervención con evidencias de regresión y calidad antes/después.