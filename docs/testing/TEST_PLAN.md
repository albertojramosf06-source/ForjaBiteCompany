# TEST_PLAN — Plan de Pruebas del Proyecto

> El 16/12/2026 se verificó main en f4e07bb tras integrar las PR #79 y #81. Las 176 pruebas pasaron sin fallos, errores ni omisiones. [Evidencia de verificación](../auditoria-final-s10.md).

> **Ingeniería del Software II · Laboratorio 2026-2027**  
> Este documento recoge la estrategia global de pruebas del proyecto y se actualiza progresivamente durante las sesiones S6–S8 y el resto del desarrollo.
>
> **Es un único documento para todo el proyecto.** No debe duplicarse por cada issue, historia de usuario o prueba. Los casos y pruebas relevantes se registran de forma resumida en las tablas y solo se documentan con mayor detalle cuando exista una decisión, carencia, defecto o evidencia especialmente significativa.
>
> El objetivo no es maximizar el número de tests ni alcanzar un porcentaje aislado de cobertura, sino comprobar comportamientos relevantes mediante pruebas comprensibles, reproducibles y capaces de detectar defectos.

---

## 1. Identificación

- **Equipo / empresa:** ForjaBiteCompany  
- **Repositorio:** [albertojramosf06-source/ForjaBiteCompany](https://github.com/albertojramosf06-source/ForjaBiteCompany)  
- **Versión del documento:** 1.0, para la entrega `v1.0.0`
- **Responsable de mantener el plan:** Carlos Ramos Cabañas  
- **Sprint / iteración actual:** Iteración 7, la del cierre ([planificación](../planificacion.md))  
- **Última actualización:** 16/12/2026. Cierre para la entrega final (#58), por Carlos: flujos, última ejecución, cobertura y pendientes. 15/12/2026: corrección de las pruebas débiles de §7 (#57), por Carlos. 14/12/2026: regresión del Hito 3 (#46), por Carlos. Cierre documental de S7 tras la integración del 09/12/2026 (verificación S7 y nueva prueba CP-33 por Alejandro; CP-33 reforzado tras la revisión de Alberto).

---

## 2. Estrategia general de pruebas

### Objetivo

> Indicar brevemente qué pretende conseguir el equipo con las pruebas automatizadas y qué comportamientos considera prioritario proteger.

Proteger los flujos integrados en `main`: registro de usuarios (#10), registro de propietarios (#11) e inicio de sesión (#12). Que un alta correcta se guarda con su rol y se recupera; que los datos vacíos, duplicados o incorrectos se rechazan con un error controlado y sin guardar nada; y que solo se accede con credenciales correctas, con la contraseña guardada cifrada.

Después se añadieron los demás flujos: publicar, consultar y buscar alojamientos, reservar, pagar, contestar solicitudes, guardar en la lista de deseos y la entrada por roles. En ellos se protege sobre todo que cada rol haga solo lo suyo, que no se solapen las reservas y que el importe y la devolución sean los correctos.

### Prioridades actuales

- Flujos funcionales críticos.
- Reglas de negocio relevantes.
- Validaciones y errores controlados.
- Persistencia y consultas significativas.
- Comportamientos propensos a fallo.
- Funcionalidades modificadas o susceptibles de regresión.

### Tipos de prueba utilizados

| Tipo | Cuándo se utiliza | Ejemplos en el proyecto |
|---|---|---|
| Unitaria | Para comprobar una clase, método o regla de negocio de forma aislada | `UsuarioControllerErrorTests` (controlador con el servicio simulado con Mockito, sin Spring) |
| Integración | Para comprobar la colaboración entre varios componentes o con persistencia | `UsuarioServiceTests`, `ReservaServiceTests`, `BusquedaPropiedadesTests`, `UsuarioRepositoryTests` y `ReservaRepositoryTests` (Spring + base H2 de prueba) |
| Web / controlador | Para comprobar rutas, formularios o respuestas cuando aporte valor | `UsuarioControllerTests` (formularios `/usuarios/registro` y `/propietarios/registro` con MockMvc), `SesionControllerTests` (`/iniciar-sesion`), `PropiedadControllerTests`, `ReservaControllerTests` y `MenuControllerTests` |

> El equipo no tiene que utilizar todos los tipos de prueba en todas las funcionalidades. Debe seleccionar el nivel de prueba adecuado al comportamiento que quiere proteger.

---

## 3. Funcionalidades y comportamientos prioritarios

> Registrar aquí los principales flujos o comportamientos que el equipo considera relevantes para probar. No es necesario incluir todas las issues del proyecto.

| ID | Funcionalidad / comportamiento | Issue o requisito relacionado | Motivo de prioridad | Estado de pruebas |
|---|---|---|---|---|
| FP-01 | Registro de usuarios | #10 y ampliación de validaciones #36 | Primer flujo integrado en `main`; reglas de negocio, datos propensos a fallo (vacíos, duplicados, límites) y persistencia | Cubierto |
| FP-02 | Registro de propietarios | #11 (PR #39, integrada en `main`) | Reutiliza el registro y añade el rol; no debe cambiar el registro de usuarios | Cubierto |
| FP-03 | Inicio de sesión | #12 (PR #40, integrada en `main`) | Credenciales, mensaje de error claro y contraseña cifrada | Cubierto |
| FP-04 | Publicar alojamientos | #5 | Solo puede el propietario; límites de los textos y del precio | Cubierto |
| FP-05 | Consultar un alojamiento | #14 | Lo ve cualquiera, sin datos del propietario; qué pasa si no existe | Cubierto |
| FP-06 | Buscar alojamientos | #4 | Los ocupados no pueden salir; fechas que solo se tocan | Cubierto |
| FP-07 | Reservar un alojamiento | #59 y #60 | No puede haber dos reservas que se solapen; fechas e importe | Cubierto |
| FP-08 | Confirmar o rechazar solicitudes | #61 | Solo contesta el propietario de ese alojamiento | Cubierto |
| FP-09 | Mis reservas | #62 | Cada inquilino ve solo las suyas | Cubierto |
| FP-10 | Pago simulado | #63 | Se paga al reservar y se devuelve si se rechaza | Cubierto |
| FP-11 | Lista de deseos | #64 | No se repiten y son solo del inquilino | Cubierto |
| FP-12 | Errores junto al campo | #65 | Que se sepa qué hay que corregir sin perder lo escrito | Cubierto |
| FP-13 | Entrada por roles y menú | #80 | Es lo primero que se ve; no se entra con un rol que no es el de la cuenta | Cubierto, salvo lo que hacen el CSS y `menu.js` |

Los casos CP del §4 son los de FP-01 a FP-03. Los de FP-04 a FP-13 están en el apartado de cada funcionalidad, al final del documento.

---

## 4. Catálogo de casos de prueba

> Los casos se diseñan primero en lenguaje natural. Después, cuando proceda, se automatizan con JUnit.

| ID | Funcionalidad | Criterio protegido | Tipo de caso | Entrada / situación | Resultado esperado | Prioridad |
|---|---|---|---|---|---|---|
| CP-01 | Registro de usuarios | #10: el usuario queda guardado y se puede recuperar | Válido | BD vacía; email, nombre, apellidos y DNI válidos (`ana@example.com`, `12345678Z`) | Se guarda con id y se recupera con los mismos datos | Alta |
| CP-02 | Registro de usuarios | #10: el usuario introduce sus datos de registro | Válido | BD vacía; mismos datos enviados desde el formulario `/usuarios/registro` | Redirige a `/`, muestra una vez "Tu usuario se ha registrado correctamente.", ofrece iniciar sesión y hay 1 usuario tras recargar | Alta |
| CP-03 | Registro de usuarios | #36: pasaporte con país emisor | Válido | BD vacía; pasaporte `ab12345` con país `fr` | Se guarda como `AB12345` / `FR` | Media |
| CP-04 | Registro de usuarios | #36: datos normalizados | Válido | BD vacía; `"  ANA@Example.COM  "` y DNI `12345678z` | Se guarda `ana@example.com` y `12345678Z` | Media |
| CP-05 | Registro de usuarios | #36: DNI conservado como texto | Válido | BD vacía; DNI `00000000t` | Se guarda `00000000T` sin perder los ceros | Media |
| CP-06 | Registro de usuarios | #10: no se permiten datos obligatorios vacíos | Inválido | BD vacía; cada obligatorio `null`, vacío o solo espacios | Error "Todos los campos son obligatorios." y no se guarda nada | Alta |
| CP-07 | Registro de usuarios | #10: no se permiten dos usuarios con el mismo email | Inválido | Ya existe `ana@example.com`; otro usuario con ese email (también en mayúsculas) | Error "Ya existe un usuario con ese email." y sigue habiendo 1 usuario | Alta |
| CP-08 | Registro de usuarios | #10: no se permiten dos usuarios con el mismo email | Inválido | BD vacía; dos altas simultáneas con el mismo email | Solo se guarda 1 usuario; la otra petición recibe un error controlado | Alta |
| CP-09 | Registro de usuarios | #36: email con formato válido | Inválido | BD vacía; emails mal formados (`ana`, `ana@`, `@example.com`…) | Error de email y no se guarda nada | Media |
| CP-10 | Registro de usuarios | #36: DNI con letra de control correcta | Inválido | BD vacía; `12345678A`, `1234567Z`, `X1234567L`… | Error "El DNI debe tener ocho cifras y una letra de control correcta." y no se guarda nada | Media |
| CP-11 | Registro de usuarios | #36: documento único | Inválido | Ya existe el DNI `12345678Z`; otro usuario con el mismo DNI | Error y sigue habiendo 1 usuario | Media |
| CP-12 | Registro de usuarios | #36: pasaporte con país y formato válidos | Inválido | BD vacía; pasaporte sin país, con país `XX` o con espacios o signos | Error y no se guarda nada | Media |
| CP-13 | Registro de usuarios | #36: pasaporte único por país | Inválido | Ya existe `AB12345` / `FR`; otro usuario con `AB12345` / `FR` | Error (con `DE` sí se admite) | Media |
| CP-14 | Registro de usuarios | #36: tipo de documento DNI o pasaporte | Inválido | BD vacía; tipo de documento vacío o `NIE` | Error y no se guarda nada | Media |
| CP-15 | Registro de usuarios | #36: nombre y apellidos hasta 255 caracteres | Límite | Nombre y apellidos de 255 y de 256 caracteres | 255 se acepta; 256 se rechaza | Media |
| CP-16 | Registro de usuarios | #36: email hasta 255 caracteres | Límite | Email de 255 y de 256 caracteres | 255 se acepta; 256 se rechaza | Media |
| CP-17 | Registro de usuarios | #36: parte local del email hasta 64 caracteres | Límite | Parte local de 64 y de 65 caracteres | 64 se acepta; 65 se rechaza | Media |
| CP-18 | Registro de usuarios | #36: pasaporte de 1 a 32 caracteres | Límite | Pasaporte de 1, 32 y 33 caracteres | 1 y 32 se aceptan; 33 se rechaza | Media |
| CP-19 | Registro de propietarios | #11: el propietario queda guardado y se puede recuperar | Válido | BD vacía; datos válidos de propietario (`pedro@example.com`, `12345678Z`) | Se guarda con id y rol `PROPIETARIO` y se recupera con los mismos datos | Alta |
| CP-20 | Registro de propietarios | #11: el propietario introduce sus datos de registro | Válido | BD vacía; mismos datos enviados desde el formulario `/propietarios/registro` | Redirige a `/`, muestra una vez "Te has registrado como propietario correctamente.", ofrece iniciar sesión y hay 1 usuario con rol `PROPIETARIO` tras recargar | Alta |
| CP-21 | Registro de usuarios | #11 no cambia el registro de usuarios | Regresión | BD vacía; alta desde `registrarUsuario` y formulario `/usuarios/registro` | Se guarda con rol `INQUILINO` y el formulario de usuarios sigue igual | Media |
| CP-22 | Registro de propietarios | #11: no se permiten datos obligatorios vacíos | Inválido | BD vacía; cada obligatorio `null`, vacío o solo espacios | Error "Todos los campos son obligatorios.", conserva los datos en el formulario y no se guarda nada | Alta |
| CP-23 | Registro de propietarios | #11: no se permiten dos propietarios con el mismo email | Inválido | Ya existe el propietario `pedro@example.com`; otro propietario con ese email | Error "Ya existe un usuario con ese email." y sigue habiendo 1 usuario | Alta |
| CP-24 | Registro de propietarios | #11 (riesgo): sin doble rol hasta que responda el cliente (#15) | Inválido | Ya existe el inquilino `ana@example.com`; propietario con ese email | Error y sigue habiendo 1 usuario | Media |
| CP-25 | Inicio de sesión | #12: con credenciales correctas se permite el acceso | Válido | Usuario registrado; email en mayúsculas o con espacios y contraseña correcta | Devuelve el usuario con su rol (`INQUILINO` o `PROPIETARIO`) | Alta |
| CP-26 | Inicio de sesión | #12: el usuario introduce sus credenciales | Válido | Propietario registrado; credenciales correctas desde el formulario `/iniciar-sesion` | Redirige a `/`, muestra "Has iniciado sesión como Pedro." y guarda el rol en la sesión | Alta |
| CP-27 | Inicio de sesión | #12: credenciales incorrectas rechazadas con un mensaje claro | Inválido | Usuario registrado; contraseña incorrecta | Error "El email o la contraseña no son correctos.", sin sesión y conservando el email | Alta |
| CP-28 | Inicio de sesión | #12: no se permite el acceso a un usuario no registrado | Inválido | BD vacía; email no registrado | Error "El email o la contraseña no son correctos." y sin sesión | Alta |
| CP-29 | Inicio de sesión | #12: el usuario introduce sus credenciales | Inválido | Email o contraseña `null`, vacíos o solo espacios | Error y no se inicia sesión | Media |
| CP-30 | Registro de usuarios | #12 (riesgo): "almacenamiento inseguro de contraseñas" | Válido | BD vacía; alta con contraseña `secreta123` | Se guarda el hash de BCrypt, nunca la contraseña, y no se devuelve en el formulario tras un error | Alta |
| CP-31 | Registro de usuarios | #12: contraseña de 8 a 72 caracteres | Inválido | BD vacía; contraseña vacía, corta (`corta`) o demasiado larga | Error y no se guarda nada | Media |
| CP-32 | Registro de usuarios | #12: mínimo 8 caracteres y máximo 72 bytes | Límite | Contraseñas ASCII de 7, 8, 9, 72 y 73 caracteres; 37 "ñ" (74 bytes) | 7 se rechaza con "La contraseña debe tener entre 8 y 72 caracteres." y sin guardar; 8, 9 y 72 se aceptan; 73 caracteres ASCII y 74 bytes se rechazan | Media |
| CP-33 | Inicio de sesión | #12: rechazo de contraseñas superiores a 72 bytes | Inválido / Límite | Usuario registrado con una contraseña ASCII de 72 caracteres; inicio de sesión con esa misma contraseña más un carácter (73) | Error "El email o la contraseña no son correctos." | Alta |
| CP-34 | Registro de propietarios | #11: no se permiten dos propietarios con el mismo email | Inválido | La base de datos rechaza el alta (por ejemplo, dos altas a la vez con el mismo email) | Error "No se ha podido guardar el propietario. Revisa los datos y comprueba que el email o el documento no estén registrados.", conserva los datos y no confirma el registro | Media |

### Convención

- **Válido:** comprueba comportamiento esperado con datos correctos.
- **Inválido:** comprueba que una entrada o situación incorrecta se trata de forma controlada.
- **Límite:** comprueba valores frontera o casos especialmente sensibles.
- **Regresión:** protege un comportamiento ante cambios futuros.

---

## 5. Particiones de equivalencia y valores límite

> Utilizar esta sección únicamente en los comportamientos donde estas técnicas aporten valor. No es necesario rellenarla para cada prueba.

### Particiones de equivalencia

| Dato / condición | Partición válida | Partición inválida | Casos asociados |
|---|---|---|---|
| Campos obligatorios | Con texto | `null`, vacío o solo espacios | CP-01, CP-06 |
| Email | Formato válido y no registrado | Mal formado; ya registrado | CP-01, CP-07, CP-09 |
| DNI | Ocho cifras y letra correcta, no registrado | Letra incorrecta o longitud mala; ya registrado | CP-01, CP-10, CP-11 |
| Pasaporte | País válido y de 1 a 32 letras o cifras | Sin país; país inexistente; espacios o signos; repetido en el mismo país | CP-03, CP-12, CP-13 |
| Tipo de documento | `DNI` o `PASAPORTE` | Vacío u otro tipo (`NIE`) | CP-01, CP-14 |
| Rol | `registrarUsuario` guarda `INQUILINO`; `registrarPropietario` guarda `PROPIETARIO` | Email ya registrado con el otro rol | CP-19, CP-21, CP-24 |
| Contraseña al registrar | De 8 a 72 caracteres, hasta 72 bytes (límite de BCrypt) | Vacía; menos de 8 caracteres; más de 72 bytes | CP-30, CP-31, CP-32 |
| Credenciales al iniciar sesión | Email registrado y contraseña correcta | Contraseña incorrecta; email no registrado; vacíos | CP-25, CP-27, CP-28, CP-29 |

### Valores límite

| Dato / condición | Valores límite relevantes | Comportamiento esperado | Casos asociados |
|---|---|---|---|
| Nombre y apellidos | 255 / 256 caracteres | 255 se acepta; 256 se rechaza | CP-15 |
| Email completo | 255 / 256 caracteres | 255 se acepta; 256 se rechaza | CP-16 |
| Parte local del email | 64 / 65 caracteres | 64 se acepta; 65 se rechaza | CP-17 |
| Número de pasaporte | 1 y 32 / 33 caracteres | 1 y 32 se aceptan; 33 se rechaza | CP-18 |
| Contraseña | 7 / 8 / 9 caracteres ASCII en el mínimo; 72 / 73 caracteres ASCII y 74 bytes en el máximo | 7 se rechaza; 8, 9 y 72 se aceptan; 73 caracteres ASCII y 74 bytes se rechazan. El mínimo tiene ambos vecinos; no se declara completado el análisis pesado del máximo | CP-32 |

---

## 6. Pruebas automatizadas implementadas

> Relacionar los casos diseñados con las pruebas JUnit existentes. Una prueba puede cubrir uno o varios casos relacionados si está justificado.

| ID caso | Clase / método JUnit | Tipo | Comportamiento protegido | Estado |
|---|---|---|---|---|
| CP-01 | `UsuarioServiceTests.registrarUsuarioConDatosCorrectos`, `UsuarioRepositoryTests.testGuardarYRecuperarUsuario` | Integración | Alta correcta guardada y recuperada | Implementada |
| CP-02 | `UsuarioControllerTests.testRegistrarDesdeFormularioYMostrarConfirmacion` | Web | Alta desde el formulario con confirmación | Implementada |
| CP-03 | `UsuarioServiceTests.pasaporteNormalizadoYUnicoPorPais`, `UsuarioControllerTests.testRegistrarPasaporteDesdeFormulario` | Integración y Web | Alta con pasaporte | Implementada |
| CP-04 | `UsuarioServiceTests.normalizarEmailNombreYDocumento` | Integración | Normalización de email, nombre y documento | Implementada |
| CP-05 | `UsuarioServiceTests.conservarCerosInicialesDelDni` | Integración | DNI sin perder ceros | Implementada |
| CP-06 | `UsuarioServiceTests.rechazarCadaCampoObligatorioVacio`, `UsuarioControllerTests.testRechazarCamposVaciosYConservarDatos`, `UsuarioControllerTests.testRechazarPeticionSinDocumento` | Integración y Web | Obligatorios vacíos rechazados sin guardar | Implementada |
| CP-07 | `UsuarioServiceTests.rechazarEmailDuplicado`, `UsuarioServiceTests.normalizarEmailNombreYDocumento`, `UsuarioControllerTests.testRechazarEmailRepetidoDesdeFormulario`, `UsuarioRepositoryTests.testBaseDeDatosImpideEmailRepetido` | Integración y Web | Email duplicado rechazado | Implementada |
| CP-08 | `UsuarioControllerTests.testDosRegistrosSimultaneosConMismoEmailCreanUnaSolaFila`, `UsuarioControllerErrorTests.errorDeIntegridadConservaLosDatosYSoloMuestraError` | Web y Unitaria | Duplicado simultáneo con error controlado | Implementada |
| CP-09 | `UsuarioServiceTests.rechazarEmailsMalFormados`, `UsuarioControllerTests.testPeticionDirectaRechazaEmailIncorrectoYLongitudExcesiva` | Integración y Web | Email mal formado rechazado | Implementada |
| CP-10 | `UsuarioServiceTests.rechazarDniIncorrecto`, `UsuarioControllerTests.testValidarDniEnServidorYConservarDocumento` | Integración y Web | DNI incorrecto rechazado | Implementada |
| CP-11 | `UsuarioServiceTests.rechazarDniDuplicado`, `UsuarioRepositoryTests.testBaseDeDatosImpideDniRepetido` | Integración | DNI duplicado rechazado | Implementada |
| CP-12 | `UsuarioServiceTests.rechazarPasaporteSinPaisOConCaracteresInvalidos` | Integración | Pasaporte incompleto o mal formado rechazado | Implementada |
| CP-13 | `UsuarioServiceTests.pasaporteNormalizadoYUnicoPorPais`, `UsuarioRepositoryTests.testBaseDeDatosImpideDocumentoRepetido` | Integración | Pasaporte duplicado en el mismo país rechazado | Implementada |
| CP-14 | `UsuarioServiceTests.rechazarTipoDeDocumentoAusente`, `UsuarioServiceTests.rechazarTipoDeDocumentoDesconocido` | Integración | Tipo de documento obligatorio y conocido | Implementada |
| CP-15 | `UsuarioServiceTests.respetarLimitesDeNombreYApellidos` | Integración | Límite de nombre y apellidos | Implementada |
| CP-16 | `UsuarioServiceTests.aceptarEmailEnLimiteYRechazarElSiguienteCaracter` | Integración | Límite del email | Implementada |
| CP-17 | `UsuarioServiceTests.aceptarEmailEnLimiteYRechazarElSiguienteCaracter`, `UsuarioServiceTests.rechazarEmailDemasiadoLargo` | Integración | Límite de la parte local del email | Implementada |
| CP-18 | `UsuarioServiceTests.aceptarLimitesDePasaporte`, `UsuarioServiceTests.rechazarPasaporteSinPaisOConCaracteresInvalidos` | Integración | Límite del pasaporte | Implementada |
| CP-19 | `UsuarioServiceTests.registrarPropietarioConDatosCorrectos`, `UsuarioRepositoryTests.testGuardarYRecuperarPropietarioConSuRol` | Integración | Alta de propietario guardada con su rol y recuperada | Implementada |
| CP-20 | `UsuarioControllerTests.testRegistrarPropietarioDesdeFormularioYMostrarConfirmacion`, `UsuarioControllerTests.testMostrarFormularioDePropietario` | Web | Alta de propietario desde el formulario con confirmación | Implementada |
| CP-21 | `UsuarioServiceTests.registrarUsuarioGuardaRolInquilino`, `UsuarioControllerTests.testFormularioDeUsuariosNoCambia` | Integración y Web | El registro de usuarios sigue guardando `INQUILINO` | Implementada |
| CP-22 | `UsuarioServiceTests.rechazarPropietarioConCampoObligatorioVacio`, `UsuarioControllerTests.testRechazarCamposVaciosDePropietarioYConservarDatos` | Integración y Web | Obligatorios vacíos de propietario rechazados sin guardar | Implementada |
| CP-23 | `UsuarioServiceTests.rechazarPropietarioConEmailRepetido` | Integración | Email de propietario repetido rechazado | Implementada |
| CP-24 | `UsuarioServiceTests.rechazarPropietarioConEmailDeInquilino` | Integración | Sin doble rol con el mismo email | Implementada |
| CP-25 | `UsuarioServiceTests.iniciarSesionConCredencialesCorrectas`, `UsuarioServiceTests.propietarioIniciaSesionConSuRol`, `UsuarioRepositoryTests.testBuscarUsuarioPorEmailSinDistinguirMayusculas` | Integración | Acceso con credenciales correctas y rol del usuario | Implementada |
| CP-26 | `SesionControllerTests.testIniciarSesionCorrectaGuardaUsuarioYRolEnLaSesion`, `SesionControllerTests.testMostrarFormularioDeInicioSesion`, `SesionControllerTests.testInicioEnlazaAlInicioDeSesion` | Web | Inicio de sesión desde el formulario con el rol en la sesión | Implementada |
| CP-27 | `UsuarioServiceTests.rechazarContrasenaIncorrecta`, `SesionControllerTests.testRechazarContrasenaIncorrectaYConservarEmail` | Integración y Web | Contraseña incorrecta rechazada con mensaje genérico | Implementada |
| CP-28 | `UsuarioServiceTests.rechazarUsuarioNoRegistrado`, `SesionControllerTests.testRechazarUsuarioNoRegistrado` | Integración y Web | Usuario no registrado rechazado | Implementada |
| CP-29 | `UsuarioServiceTests.rechazarCredencialesVacias` | Integración | Credenciales vacías rechazadas | Implementada |
| CP-30 | `UsuarioServiceTests.guardarContrasenaCifrada`, `UsuarioControllerTests.testNoDevolverLaContrasenaTrasUnError`, `UsuarioControllerTests.testFormularioDeRegistroPideContrasena` | Integración y Web | Contraseña guardada cifrada y no devuelta en el formulario | Implementada |
| CP-31 | `UsuarioServiceTests.rechazarContrasenaNoValidaAlRegistrar` | Integración | Contraseña no válida rechazada sin guardar | Implementada |
| CP-32 | `UsuarioServiceTests.aceptarContrasenaEnLosLimites`, `rechazarContrasenaNoValidaAlRegistrar`, `rechazarContrasenaDeSieteCaracteresSinGuardarUsuario`, `aceptarContrasenaDeOchoCaracteresYRecuperarUsuario`, `aceptarContrasenaDeNueveCaracteresYRecuperarUsuario` | Integración | Límites de la contraseña; 7 con mensaje exacto y cero filas; 8 y 9 con recuperación y rol | Ampliación de #43 integrada en #44 |
| CP-33 | `UsuarioServiceTests.rechazarContrasenaDemasiadoLargaAlIniciarSesion` | Integración | Rechazo de contraseñas superiores a 72 bytes durante el inicio de sesión | Implementada |
| CP-34 | `UsuarioControllerErrorTests.errorDeIntegridadDePropietarioConservaLosDatosYSoloMuestraError` | Unitaria | Error controlado si la base de datos rechaza al propietario | Implementada (#57) |

### Criterios de diseño

Las pruebas implementadas deberían, cuando resulte aplicable:

- seguir una estructura comprensible **Arrange – Act – Assert**;
- tener nombres descriptivos;
- utilizar datos de prueba claros;
- contener aserciones significativas;
- comprobar un objetivo entendible;
- fallar cuando se rompe el comportamiento protegido;
- evitar dependencias innecesarias de detalles internos;
- ser repetibles desde Maven.

---

## 7. Revisión de calidad de las pruebas

> Esta sección sirve para revisar el conjunto de pruebas, no para crear una ficha por cada test.

### Checklist general

- [x] Las pruebas están relacionadas con requisitos, criterios o comportamientos relevantes.
- [x] Existen casos válidos, inválidos y límite cuando corresponda.
- [x] Las aserciones comprueban resultados significativos.
- [x] Las pruebas pueden fallar ante defectos reales relacionados con el comportamiento protegido.
- [x] No existen pruebas vacías o que siempre pasen.
- [x] No se mezclan demasiados objetivos no relacionados en una misma prueba.
- [x] Se han detectado y corregido pruebas frágiles cuando ha sido necesario.
- [ ] El equipo comprende qué protege cada prueba relevante.
- [x] Las pruebas pueden ejecutarse de forma reproducible con Maven.

### Pruebas frágiles, débiles o poco significativas detectadas

| Prueba | Problema detectado | Decisión | Estado |
|---|---|---|---|
| `UsuarioServiceTests.rechazarCadaCampoObligatorioVacio` | Solo comprueba el tipo de excepción. Con email o documento vacíos, el error puede venir de la validación de formato y no de la de obligatorios, y la prueba no lo distingue | Modificar: ahora comprueba también el mensaje "Todos los campos son obligatorios." | Corregida (06/12/2026) y comprobada con el defecto deliberado (§8) |
| `UsuarioServiceTests.rechazarPropietarioConCampoObligatorioVacio` | Mismo problema que la anterior: solo comprueba el tipo de excepción | Modificar: ahora comprueba también el mensaje "Todos los campos son obligatorios." | Corregida (15/12/2026, #57) |
| `UsuarioServiceTests.rechazarCredencialesVacias` | Solo comprueba el tipo de excepción: no distingue el error de credenciales vacías ("Introduce tu email y tu contraseña.") del de credenciales incorrectas | Modificar: ahora comprueba también el mensaje | Corregida (15/12/2026, #57) |
| `UsuarioServiceTests.rechazarContrasenaNoValidaAlRegistrar` | Solo comprueba el tipo de excepción y mezcla dos errores: obligatorios (contraseña vacía) y longitud de la contraseña | Modificar: se separan las vacías de las de longitud incorrecta y cada grupo comprueba su mensaje | Corregida (15/12/2026, #57) |
| `UsuarioServiceTests.rechazarDniIncorrectoYDuplicado` | Mezcla dos objetivos: DNI incorrecto y DNI duplicado | Dividir: `rechazarDniIncorrecto` y `rechazarDniDuplicado`, cada una con su mensaje | Corregida (15/12/2026, #57) |
| `UsuarioServiceTests.aceptarLimitesDePasaporteYRechazarTipoDesconocido` | Mezcla dos objetivos: límites del pasaporte y tipo de documento desconocido | Dividir: `aceptarLimitesDePasaporte` y `rechazarTipoDeDocumentoDesconocido` | Corregida (15/12/2026, #57) |
| `UsuarioServiceTests.respetarLimitesDeNombreYApellidos` | No comprueba que no se guarde nada después de los rechazos. Además, Sonar (`java:S5778`, S8): las lambdas de `assertThrows` construyen el dato (`repeat(256)`) además de llamar al servicio | Modificar: los datos se preparan antes del `assertThrows` y se comprueba que solo queda el usuario válido | Corregida (15/12/2026, #57) |
| `UsuarioServiceTests.rechazarEmailDemasiadoLargo` | Sonar (`java:S5778`, S8): las lambdas de `assertThrows` construyen el email (`"a".repeat(...)`) además de llamar al servicio. Si la excepción viniese de otra llamada, la prueba pasaría sin probar el servicio (riesgo bajo: `repeat` no falla con estos valores) | Modificar: los emails se preparan antes del `assertThrows` | Corregida (15/12/2026, #57) |
| `UsuarioServiceTests.rechazarContrasenaDemasiadoLargaAlIniciarSesion` (CP-33) | Sonar (`java:S5778`, análisis del 13/12): la lambda de `assertThrows` construye la contraseña (`"a".repeat(73)`) además de llamar al servicio | Modificar: la contraseña se prepara antes del `assertThrows` | Corregida (15/12/2026, #57) |
| `UsuarioServiceTests.rechazarPasaporteSinPaisOConCaracteresInvalidos` | Solo comprueba el tipo de excepción: no distingue "Selecciona el país emisor del pasaporte.", "Selecciona un país emisor válido." y el error de formato. Detectado en la regresión del Hito 3 (§9) | Modificar: cada caso comprueba su campo y su mensaje (sin país, país que no existe, signos y más de 32 caracteres) | Corregida (15/12/2026, #57) |
| `RentalPlatformApplicationTests.contextLoads` | No tiene aserciones: solo falla si la aplicación no arranca | Mantener justificada | Decidido en S8: se mantiene como prueba de arranque (Sonar `java:S2699`, QUALITY_PLAN §9.6) |

---

## 8. Defecto deliberado — Evidencia S6

> Durante S6 el equipo debe introducir de forma controlada al menos un defecto para comprobar si una prueba es capaz de detectarlo.

- **Prueba seleccionada:** `UsuarioServiceTests.rechazarCadaCampoObligatorioVacio` (CP-06)  
- **Comportamiento protegido:** #10, no se permiten datos obligatorios vacíos. Un email, nombre, apellidos o documento `null`, vacío o con solo espacios se rechaza con "Todos los campos son obligatorios." y no se guarda nada.  
- **Defecto introducido:** en `UsuarioService.estaVacio` se cambia `valor.isBlank()` por `valor.isEmpty()`: un valor con solo espacios ya no cuenta como vacío. La prueba no se toca.  
- **Resultado esperado:** la prueba falla con el email `"   "`, porque llega el error de formato del email y no el de obligatorios.  
- **¿La prueba falló?:** Sí. `rechazarCadaCampoObligatorioVacio:51 expected: <Todos los campos son obligatorios.> but was: <Introduce un email válido, por ejemplo nombre@dominio.com.>`  
- **Corrección realizada:** se vuelve a poner `valor.isBlank()`; `git status` sin cambios en el código de producción.  
- **Resultado después de corregir:** la prueba vuelve a pasar y `clean verify` termina en BUILD SUCCESS.  

Antes de la mejora de §7 la prueba solo comprobaba el tipo de excepción. Con este defecto también habría fallado, pero más tarde (con el nombre `"   "` se guarda el usuario y no salta ninguna excepción) y sin decir por qué. Comprobando el mensaje, falla en el primer dato afectado y el error dice el motivo.

### Evidencia de ejecución

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
```

- **Resultado antes del defecto:** `.\mvnw.cmd test "-Dtest=UsuarioServiceTests#rechazarCadaCampoObligatorioVacio"` → Tests run: 1, Failures: 0, Errors: 0 · BUILD SUCCESS (06/12/2026 12:24)  
- **Resultado con el defecto:** mismo comando → Tests run: 1, Failures: 1, Errors: 0 · BUILD FAILURE (06/12/2026 12:26)  
- **Resultado tras la corrección:** `.\mvnw.cmd clean verify` → Tests run: 55, Failures: 0, Errors: 0, Skipped: 0 · BUILD SUCCESS  
- **Evidencia / enlace:** capturas de las tres ejecuciones en la PR #42  

> La finalidad no es romper el proyecto sin motivo, sino demostrar que la prueba puede detectar el defecto que afirma proteger.

---

## 9. Ejecución reproducible del conjunto de pruebas

### Comandos de referencia

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
```

### Estado actual

- [x] El conjunto de pruebas puede ejecutarse desde Maven.
- [x] El build completo finaliza correctamente.
- [x] Los fallos existentes están identificados y documentados.
- [x] No existen pruebas deshabilitadas o eliminadas únicamente para obtener un build verde.

### Última ejecución

- **Fecha:** 16/12/2026
- **Resultado:** BUILD SUCCESS  Tests run: 176, Failures: 0, Errors: 0, Skipped: 0 (`.\mvnw.cmd clean verify` sobre `main` en `f4e07bb`, en una copia limpia). Está en el apartado 9 de la [auditoría](../auditoria-final-s10.md)
- **Incidencias:** Ninguna

La anterior fue la de la #57, el 15/12/2026: 153 pruebas, sin fallos.

Las ejecuciones anteriores se conservan debajo y en el apartado de cada funcionalidad.

### Regresión del Hito 3 (#46) — 14/12/2026

- **Responsable:** Carlos.
- **Cambio verificado:** `68d17da` (#47) saca la validación del documento de `UsuarioService.registrar()` a `validarDocumento()`, que devuelve el país emisor normalizado. No cambia ninguna prueba.
- **Riesgo:** perder el país emisor que devuelve el método nuevo (`ES` para el DNI y el país en mayúsculas para el pasaporte). Si se pierde, el DNI se guarda sin `ES` y la comprobación de documento duplicado deja de funcionar.
- **Regresión cubierta:** las pruebas del registro (CP-01 a CP-24 y CP-30 a CP-32). Las que comprueban el riesgo directamente son:
  - `normalizarEmailNombreYDocumento` (CP-04): un DNI con país vacío se guarda con `ES`.
  - `rechazarDniIncorrectoYDuplicado` (CP-10 y CP-11): el mismo DNI enviado con país `FR` se rechaza como duplicado. Desde la #57 esta comprobación está en `rechazarDniDuplicado`.
  - `pasaporteNormalizadoYUnicoPorPais` (CP-03 y CP-13): `fr` se guarda como `FR` y el duplicado se rechaza.

  JaCoCo mantiene 56 de 56 ramas, así que se ejecutan todas las ramas de `validarDocumento()`.
- **Defecto deliberado:** en `registrar()` se quitó la asignación `paisEmisor =` delante de `validarDocumento(...)`, sin tocar las pruebas. Las tres pruebas fallaron: `normalizarEmailNombreYDocumento` (`expected: <ES> but was: <>`), `pasaporteNormalizadoYUnicoPorPais` (`expected: <FR> but was: <fr>`) y `rechazarDniIncorrectoYDuplicado` (no se lanzó la excepción). Se restauró el código con `git restore` y volvieron a pasar.
- **Comandos:**

  ```powershell
  .\mvnw.cmd test "-Dtest=UsuarioServiceTests#normalizarEmailNombreYDocumento+rechazarDniIncorrectoYDuplicado+pasaporteNormalizadoYUnicoPorPais"
  .\mvnw.cmd clean verify
  ```

- **Resultado:** 59 pruebas, 0 fallos, 0 errores y 0 omitidas; BUILD SUCCESS. JaCoCo: 131 de 141 líneas y 56 de 56 ramas.
- **Pruebas añadidas o modificadas:** ninguna; las existentes detectan el riesgo.
- **Limitaciones:** las pruebas de servicio del documento comprueban que se lanza la excepción, pero no el mensaje. De los mensajes de `validarDocumento()`, solo el del DNI se comprueba (en `UsuarioControllerTests`). Que los mensajes no cambian se comprobó revisando el diff de `68d17da`, donde se mueven sin modificarse. Queda anotado en §7.

### Ejecución de cierre del Hito 2 — 12/12/2026

El 12/12/2026 se ejecutó `.\mvnw.cmd clean verify` sobre `main` en `edb89fe`. Las 59 pruebas pasaron sin fallos, errores ni omisiones.
JaCoCo registró 129 de 139 líneas y 56 de 56 ramas cubiertas. La comprobación posterior al mantenimiento está en «Regresión del Hito 3».

### Ejecución inicial de S6 — 06/12/2026

- **Fecha:** 06/12/2026
- **Resultado:** BUILD SUCCESS  Tests run: 55, Failures: 0, Errors: 0, Skipped: 0
- **Incidencias:** el primer `.\mvnw.cmd clean verify` en `main` dio 15 errores en `UsuarioControllerTests`: no se pudo cargar el contexto porque faltaba `UsuarioRepository.class` en `target/classes`. Al repetirlo sin tocar archivos pasó. Lo atribuimos a que VS Code compilaba a la vez en `target`; no es un fallo del código.

### Ejecución S7 — 09/12/2026

- **Responsable:** Alejandro.
- **Rama:** `test/43-hito2-pruebas-ia`.
- **Comandos:** `.\mvnw.cmd test`, `.\mvnw.cmd verify` y `.\mvnw.cmd clean verify`.
- **Resultado inicial:** 58 pruebas correctas.
- **Resultado tras añadir CP-33:** 59 pruebas, 0 fallos, 0 errores y 0 omitidas.
- **Estado:** BUILD SUCCESS.
- **Informe Surefire:** `target/surefire-reports/`.

---

## 10. Verificación y relación con cobertura y calidad

> Esta sección se completa progresivamente durante S7 y S8.
>
> **Importante:** la cobertura y Sonar aportan evidencias complementarias, pero no sustituyen el diseño de buenos casos de prueba. El **Hito 2** se cierra en **S7** con pruebas y verificación automatizada; Sonar pertenece a la dimensión de **Calidad** y prepara información para el mantenimiento posterior.

### 10.1 Verificación — S7 · Maven y Surefire

> Registrar aquí la evidencia mínima de que el conjunto de pruebas puede ejecutarse de forma reproducible fuera del IDE.

- **Fecha de verificación:** 09/12/2026.
- **Rama / commit verificado:** `test/43-hito2-pruebas-ia`, commit de la nueva prueba `0864f79`.
- **Comandos ejecutados:**

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
.\mvnw.cmd clean verify
```

- **Resultado de `test`:** BUILD SUCCESS, 58 pruebas.
- **Resultado de `verify`:** BUILD SUCCESS, 58 pruebas.
- **Resultado de `clean verify` tras añadir CP-33:** BUILD SUCCESS, 59 pruebas.
- **Número de tests ejecutados:** 59 en la última ejecución.
- **Fallos o errores relevantes:** 0 fallos, 0 errores y 0 pruebas omitidas.
- **Informe Surefire:** `target/surefire-reports/`.
- **Evidencia / enlace:** [Capturas finales de Maven y JaCoCo realizadas por Alejandro el 09/12/2026](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/44#issuecomment-7561613637).

### 10.2 Cobertura — S7 · JaCoCo

- **Informe generado:** `target/site/jacoco/index.html`.
- **Cobertura global inicial:** 96 % de instrucciones y 98 % de ramas.
- **Cobertura global final:** 96 % de instrucciones y 100 % de ramas.
- **Líneas cubiertas:** 129 de 139.
- **Clase revisada:** UsuarioService.
- **Método revisado:** iniciarSesion.

- **Zonas con cobertura insuficiente:**
  - Domain: 82 % de instrucciones.
  - Web: 97 % de instrucciones.
  - Paquete principal: 37 % de instrucciones.

- **Ramas no ejercitadas inicialmente:**
  - Condición de rechazo de contraseñas superiores a 72 bytes durante el inicio de sesión (línea 107 de UsuarioService.java).

- **Mejora realizada:**
  - Nueva prueba CP-33.
  - Cobertura de ramas de UsuarioService del 98 % al 100 %.
  - Cobertura de ramas global del 98 % al 100 %.

- **Justificación:** Se ha priorizado una condición relevante del inicio de sesión. Las demás zonas sin cubrir quedan pendientes de analizar.

### 10.3 Interpretación y decisión — S7

- **Carencia o riesgo detectado:** No se comprobaba el inicio de sesión con contraseñas superiores a 72 bytes.
- **Caso del plan afectado:** CP-33, relacionado con la issue #12.
- **Decisión:** Añadir una nueva prueba de integración.
- **Cambio realizado:** Nuevo método `rechazarContrasenaDemasiadoLargaAlIniciarSesion` en UsuarioServiceTests.
- **Motivo:** Comprobar que se rechaza una contraseña demasiado larga con el mensaje de error esperado.
- **Resultado tras repetir clean verify:** 59 pruebas, 0 fallos, 0 errores y BUILD SUCCESS.
- **Mejora de cobertura:** Del 98 % al 100 % de ramas.
- **Relación con AI-02:** Verificación y mejora de las pruebas durante S7, con asistencia de IA y revisión humana.
- **Evidencia:** [Captura de la cobertura final de JaCoCo en la PR #44](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/44#issuecomment-7561613637).

#### Revisión humana de CP-33 (Alberto, 09/12/2026)

- **Comprobación:** se introdujo a mano el defecto `> 72` → `> 73` en `UsuarioService.iniciarSesion` y se ejecutó solo la prueba CP-33.
- **Versión original de CP-33:** siguió en verde con el defecto (BUILD SUCCESS, 19:26:46). Era débil: la contraseña de 73 caracteres tampoco era la registrada, así que el inicio de sesión fallaba por contraseña incorrecta y la prueba no distinguía la causa.
- **Decisión:** reforzar la prueba (commit `79a8aa9`). Se registra con una contraseña válida de 72 caracteres y se inicia sesión con esa misma más un carácter, de modo que el rechazo solo puede deberse al límite de 72 bytes.
- **Versión reforzada con el mismo defecto:** falla (BUILD FAILURE, 19:40:25): *Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown*. Sin la comprobación, el inicio de sesión con 73 caracteres se aceptaba, lo que confirma el riesgo de que BCrypt solo tenga en cuenta los primeros 72 bytes.
- **Restauración y verde final:** código restaurado con `git restore`, `git status` sin cambios en el código; `.\mvnw.cmd clean verify`: 59 pruebas, 0 fallos, 0 errores y 0 omitidas, BUILD SUCCESS, informe JaCoCo generado (19:41:28).
- **Conclusión:** el 100 % de cobertura de ramas no garantizaba que la prueba detectase el defecto; hizo falta comprobarlo con un defecto deliberado.
- **Evidencia:** revisión de Alberto en la PR #44, con la captura de JaCoCo.

### 10.4 Sonar — S8 · Contexto para nuevas necesidades de prueba

Análisis de Sonar del 12/12/2026 sobre `04a014b` (#49), el primero con la cobertura de JaCoCo importada. La decisión sobre cada incidencia está en el [QUALITY_PLAN §9.6](../quality/QUALITY_PLAN.md).

- Problemas o incidencias que sugieren añadir o revisar pruebas:
  - **Cobertura:** Sonar registra un 94,9 %, el mismo dato que JaCoCo (129 de 139 líneas y 56 de 56 ramas). Quedan 10 líneas sin cubrir:
    - 6 en `Usuario`: `setEmail`, `setNombre` y `setApellidos`. Ningún código los usa, así que no protegen ningún comportamiento y no se añade prueba.
    - 2 en `UsuarioController`: el error de integridad (`DataIntegrityViolationException`) del registro de propietarios. En el registro de usuarios sí se prueba (CP-08, `UsuarioControllerErrorTests`); se puede añadir la misma prueba para propietarios (§11).
    - 2 en `RentalPlatformApplication`: el método `main`. Las pruebas arrancan Spring sin pasar por él y el arranque ya lo comprueba `contextLoads`.
  - **`java:S2699`** en `RentalPlatformApplicationTests.contextLoads` (sin aserciones): se mantiene como prueba de arranque, como ya recogía §7.
  - **`java:S5778`** en `UsuarioServiceTests.respetarLimitesDeNombreYApellidos` y `rechazarEmailDemasiadoLargo`: las lambdas de `assertThrows` hacen más de una llamada. Riesgo bajo; se registra en §7 para preparar los datos antes del `assertThrows`.
  - **`java:S3776`** (complejidad de `UsuarioService.registrar`): se corregirá en el Hito 3 (#46). Las pruebas actuales del registro (CP-01 a CP-24 y CP-30 a CP-32) son la regresión y deben seguir en verde después del cambio.
  - **Actualización del 14/12/2026 (Hito 3):** en el análisis del 13/12 sobre `ffe1a8a`, la `java:S3776` aparece resuelta. La cobertura sigue en el 94,9 % (131 de 141 líneas y 56 de 56 ramas) y las 10 líneas sin cubrir son las mismas. Sonar marca también `java:S5778` en CP-33 (`rechazarContrasenaDemasiadoLargaAlIniciarSesion`); se registra en §7.

- Pruebas añadidas o modificadas como consecuencia del análisis de calidad:
  - Ninguna en S8. El análisis deja la línea base; los cambios se harán en el Hito 3 y se comprobarán con un nuevo análisis.
  - Ninguna en el Hito 3. La regresión se hizo con las pruebas existentes y un defecto deliberado (§9).
  - **Actualización del 15/12/2026 (#57):** se añade la prueba del error de integridad de propietarios (CP-34) y se preparan los datos antes del `assertThrows` en las tres pruebas marcadas con `java:S5778`. Falta comprobarlo con un análisis nuevo de Sonar.
  - `.\mvnw.cmd clean verify` del 12/12/2026: 59 pruebas, 0 fallos, 0 errores y 0 omitidas, BUILD SUCCESS. No se ha eliminado ni desactivado ninguna prueba.

> **La cobertura no se interpreta como un objetivo aislado.** Debe relacionarse con requisitos, casos de prueba, defectos que se pretende detectar y zonas relevantes del código.

---

## 11. Pendientes y evolución del plan

| Pendiente / mejora | Motivo | Prioridad | Responsable | Estado |
|---|---|---|---|---|
| Defecto deliberado (§8) | Exigido en S6 para demostrar que una prueba detecta el defecto que protege | Alta | Carlos | Hecho (06/12/2026) |
| Corregir las pruebas débiles de §7 | Deben fallar por la razón correcta | Media | Carlos | Hecho (15/12/2026, #57): corregidas las 9 que quedaban y comprobado con un defecto deliberado |
| Añadir casos y pruebas del registro de propietarios (FP-02) | #11 integrada en `main` | Alta | Carlos | Hecho: CP-19 a CP-24 |
| Añadir casos y pruebas del inicio de sesión (FP-03) | #12 integrada en `main` | Alta | Carlos | Hecho: CP-25 a CP-32 |
| Hito 2: prueba propuesta por la IA, revisada y mejorada por el equipo (`docs/ai/AI-02-hito-pruebas-verificacion.md`) | Exigido en S6 y S7 | Alta | Carlos | Hecho en #44. Jorge revisó la propuesta de Codex para CP-32, Alejandro verificó S7 y Alberto reforzó CP-33 |
| Selector de documento con JavaScript | Las pruebas web usan MockMvc, sin navegador | Baja | Equipo | Pendiente |
| Revisar los casos si el cliente cambia los datos obligatorios o el documento | Modelo de usuario provisional, pendiente de #15 | Media | Equipo | Pendiente |
| Verificación y mejora de cobertura S7 | JaCoCo detectó una rama sin cubrir en iniciarSesion | Alta | Alejandro | Hecho: CP-33 implementado, 59 pruebas correctas y 100 % de cobertura de ramas |
| Regresión del Hito 3 (#46) | S9: comprobar que la refactorización de `registrar()` conserva el comportamiento | Alta | Carlos | Hecho (14/12/2026): 59 pruebas y defecto deliberado detectado (§9) |
| Probar el error de integridad del registro de propietarios | Sonar y JaCoCo (S8): son 2 de las 10 líneas sin cubrir; en usuarios sí está probado (CP-08) | Baja | Carlos | Hecho (15/12/2026, #57): CP-34 |
| Repetir Sonar y JaCoCo sobre la versión final | Las cifras anteriores eran de antes de la #80 | Alta | Jorge | Hecho (16/12/2026, #82) |
| Probar en un navegador lo que hacen `menu.js`, `reserva.js` y el cambio de rol al entrar | MockMvc no ejecuta JavaScript ni CSS; ahora se comprueba a mano | Media | Equipo | Pendiente |

El plan debe actualizarse cuando:

- se incorporen nuevas funcionalidades relevantes;
- cambien criterios o reglas de negocio;
- se detecten defectos significativos;
- se añadan o eliminen pruebas importantes;
- se detecten pruebas frágiles;
- JaCoCo muestre zonas relevantes no ejercitadas;
- la verificación S7 produzca una decisión sobre añadir, mejorar o justificar pruebas;
- Sonar revele nuevas necesidades de verificación;
- cambie la estrategia de pruebas del equipo.

---

## 12. Resumen del estado de pruebas

> Cifras del 16/12/2026 sobre `main` en `f4e07bb`, con las #79 y #81 integradas. Desde entonces solo ha cambiado documentación.

El 15/12/2026 se corrigieron las pruebas débiles de §7 (#57) y `.\mvnw.cmd clean verify` terminó con 153 pruebas y BUILD SUCCESS.

- **Principales comportamientos protegidos:** registro de usuarios y propietarios, inicio de sesión, publicación, consulta y búsqueda de alojamientos, reservas, solicitudes, pago simulado, lista de deseos, entrada por roles y menú.
- **Pruebas automatizadas relevantes:** 176 pruebas correctas, sin fallos, errores ni omisiones. A las 153 de la #76 se suman 10 de la entrada y el menú (#80) y 13 casos de `RegistroCorreoTests` sobre límites, normalización, formato y errores simultáneos. Los nombres de §6 se han actualizado según la [tabla de equivalencias](../quality/evidencias/sonar-s10-3cf270b/nombres.tsv). Cada funcionalidad nueva tiene su apartado al final de este documento.
- **Cobertura:** JaCoCo registra 515/526 líneas (97,91 %) y 185/190 ramas (97,37 %). Antes de la #80 eran 506/517 (97,87 %) y 179/184 (97,28 %). Como referencia histórica, la medición del 14/12/2026 con 59 pruebas dio un 92,91 % de líneas (131/141) y 100 % de ramas (56/56). No incluye las funcionalidades integradas después.
- **Carencias actuales:** las pruebas miran el contenido de las páginas, no cómo se ven, así que el diseño y lo que hace JavaScript hay que comprobarlos en el navegador (ver #61 y #80).
- **Sonar (S8):** La [importación de JaCoCo](../quality/evidencias/sonar-s8/README.md) quedó verificada el 12/12 en #49.
- **Sonar (S10):** cobertura global del 97,8 % y del 98,8 % en código nuevo. El Quality Gate falla por 352 incidencias nuevas de mantenibilidad, 7 de ellas bloqueantes. No hay ninguna de seguridad ni de fiabilidad. La causa y la decisión están en el [Plan de Calidad](../quality/QUALITY_PLAN.md).
- **Próxima prioridad de pruebas:** probar en un navegador lo que hacen JavaScript y el CSS.
- **Estado general:** El 09/12/2026 se integraron en `main` el plan inicial y las pruebas de #41 mediante la [PR #42](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/42) (`e71ed9b`) y la ampliación de #43 con JaCoCo mediante la [PR #44](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/44) (`edb89fe`). El 12/12/2026 se integró la refactorización del Hito 3 (#47); su regresión está en el §9.

### Ampliación local #43 del 08/12/2026

La evidencia del 06/12 se conserva. Codex ejecutó tres pruebas de CP-32 en verde;
introdujo temporalmente `< 7` en vez de `< 8` y la prueba de 7 falló porque no se
lanzó IllegalArgumentException. Restauró producción byte a byte; `clean verify`
volvió a verde: 58 pruebas, 0 fallos, errores u omitidas. No se eliminan tests.
Diseño asistido, propuesta inicial, decisión de Jorge de ampliar con 8 y 9,
comandos y limitaciones: [AI-02](../ai/AI-02-hito-pruebas-verificacion.md).
El 08/12 aún faltaban la verificación de S7 y la integración. El 09/12, con CP-33, la suite pasó de 58 a 59 pruebas.

## Ampliación funcional posterior al Hito 2 · Publicación (#5)

Los siguientes casos de `PropiedadControllerTests` usan MockMvc y una H2 aislada. Las mediciones anteriores se conservan como evidencia de sus respectivas versiones.

Para CP-02 y CP-20, comprobar también el JAR con Tomcat. Abrir una sesión limpia por rol con cookies permitidas, registrar la cuenta y comprobar que la redirección lleva a `/` sin `;jsessionid` y la portada responde HTTP 200. Al recargar debe desaparecer la confirmación. MockMvc por sí solo no detectó el 404 de la primera visita.

| Caso | Entrada | Comprobación |
|---|---|---|
| Alta y sesión | Propietario autenticado, vivienda inmediata o habitación con confirmación, ID ajeno en el formulario | Se guarda una sola oferta con el propietario de la sesión. Al salir se invalida la sesión y el anuncio sigue visible con precio y modalidad. |
| Precio con coma | El servidor recibe `75,50` | Se publica un único anuncio y H2 guarda exactamente `75.50`. |
| Cierre de sesión | Tras entrar como propietario, enviar POST a `/cerrar-sesion` | Se invalida la sesión autenticada y se redirige a la portada. |
| Permisos | Visitante o inquilino con rol de sesión incoherente | GET y POST redirigen al visitante al inicio de sesión o devuelven 403 al inquilino. Cero altas. |
| Datos incorrectos | Precio cero, tres decimales, nueve cifras, tipo o modalidad desconocidos | Mensaje específico, título y descripción conservados y cero altas. |
| Límites | Título vacío, título y ubicación de 101 caracteres, descripción de 1001 | Se rechazan con el mensaje del campo correspondiente. Se aceptan 100, 100 y 1000 respectivamente con precio de 0,01 €. |

## Consulta pública de inmuebles (#14)

Casos de `PropiedadControllerTests` con MockMvc y H2 sin iniciar sesión.

| Caso | Entrada | Resultado esperado |
|---|---|---|
| Catálogo vacío | Portada sin propiedades | HTTP 200, aviso de catálogo vacío y ningún enlace de detalle. |
| Catálogo con ofertas y consulta por identificador | Vivienda y habitación distintas, una con descripción larga | Enlaces independientes, resumen en portada y ficha del anuncio elegido con descripción completa y sin correo del propietario. |
| Enlace a un inmueble inexistente | Identificador sin registro en H2 | HTTP 404, mensaje comprensible y enlace al catálogo. |

## Persistencia de reservas (#59)

| Caso | Resultado esperado |
|---|---|
| Guardar y recuperar reserva | Se recuperan todos sus datos. |
| Fechas coincidentes | Se detecta la ocupación. |
| Entrada el día de salida de otra reserva | Se permite la reserva. |
| Estados de reserva | Las pendientes y confirmadas ocupan fechas; las rechazadas no. |
| Consultar reservas | Se recuperan las del inquilino y las pendientes del propietario. |

Verificación del 15/12/2026: 83 pruebas superadas, sin fallos, errores ni omisiones.

## Reserva de alojamientos (#60)

| Caso | Resultado esperado |
|---|---|
| Inquilino autenticado | Puede realizar una reserva válida. |
| Visitante o propietario | No puede realizar reservas. |
| Fechas pasadas o incorrectas | Se rechaza la reserva. |
| Fechas ocupadas | Se impide la reserva. |
| Reserva inmediata | Estado CONFIRMADA. |
| Reserva con confirmación | Estado PENDIENTE. |
| Cálculo del importe | Número de noches multiplicado por el precio por noche. |

Verificación del 15/12/2026: 97 pruebas ejecutadas correctamente, sin fallos, errores ni omisiones. BUILD SUCCESS.

## Pago simulado de una reserva (#63)

Se usan datos ficticios. El formulario permite seleccionar el método sin solicitar credenciales ni datos de tarjeta.

| Prueba | Entrada | Resultado esperado |
|---|---|---|
| Selector en la ficha | Inquilino autenticado | Aparecen crédito, débito y PayPal y se indica que el pago es simulado. |
| Alta y persistencia | Reserva con método válido | El pago queda asociado a la reserva. Se recuperan método y referencia desde H2 y el pago figura como pagado. |
| Método inválido | Ausente, vacío o EFECTIVO | Se rechaza con «Elige cómo quieres pagar.» y no se guarda la reserva. El formulario conserva las fechas. |
| Confirmación o rechazo | Propietario resuelve una solicitud pendiente | Confirmar mantiene el pago. Rechazar marca la devolución y el inquilino ve «Dinero devuelto». |

Evidencias automatizadas en `ReservaRepositoryTests`, `ReservaServiceTests` y `ReservaControllerTests`.

## Lista de deseos (#64)

Pruebas de integración en `DeseoControllerTests` con MockMvc y H2.

| Caso | Resultado esperado |
|---|---|
| Lista vacía, guardar y quitar | Se informa de la lista vacía. La ficha cambia de Guardar a Quitar y la eliminación se refleja en H2. |
| Repetir ambas acciones | Una sola fila tras dos altas y ninguna tras dos bajas. |
| Dos inquilinos | El primero ve su anuncio guardado y el segundo no lo ve. |
| Visitante o propietario | Redirección al inicio de sesión o respuesta 403, respectivamente. |
| Anuncio inexistente | Aviso de que el alojamiento ya no existe y ningún registro nuevo. |

## Consulta de mis reservas (#62)

| Caso | Resultado esperado |
|---|---|
| Consulta de reservas propias | El inquilino únicamente puede consultar sus reservas. |
| Ordenación de reservas | Se muestran ordenadas por fecha de entrada descendente. |
| Inquilino sin reservas | Se muestra un mensaje informativo. |
| Visitante sin sesión | Se redirige al inicio de sesión. |
| Acceso de un propietario | Se deniega el acceso con HTTP 403. |
| Información de la reserva | Se muestran el alojamiento, las fechas, el precio total y el estado. |
| Estados de reserva | Se distinguen los estados CONFIRMADA, PENDIENTE y RECHAZADA. |

Verificación del 15/12/2026: 100 pruebas ejecutadas correctamente, sin fallos, errores ni omisiones. BUILD SUCCESS. Tiempo de ejecución: 36,689 segundos.

Comprobación manual: pantalla sin reservas y consulta de una reserva confirmada de tres noches, con un importe total de 150 euros.

Los estados pendiente y rechazada se han verificado mediante pruebas automatizadas. No se ha realizado un nuevo análisis de SonarQube.

## Confirmar o rechazar solicitudes (#61)

| Caso | Resultado esperado |
|---|---|
| Propietario con solicitudes | Ve solo las pendientes de sus alojamientos, la que entra antes primero. |
| Confirmar | La reserva pasa a CONFIRMADA. |
| Rechazar | Pasa a RECHAZADA y las fechas quedan libres. |
| Solicitud ya contestada o que no existe | No se cambia nada y sale un aviso. |
| Otro propietario o un inquilino | No puede contestarla. |
| Faltan 3 días o menos para la entrada | Sale el aviso «Contesta pronto». Con 4 días no sale. |

Verificación del 15/12/2026: 109 pruebas ejecutadas correctamente, sin fallos, errores ni omisiones. BUILD SUCCESS.

Comprobación manual: dos solicitudes, del 28 al 31 y del 17 al 19 de diciembre. Salió primero la del 17, con 2 noches, 60 euros y el aviso.

**Error encontrado:** con la ventana estrecha, los botones Confirmar y Rechazar quedaban fuera de la pantalla, a la derecha.

- **Causa:** la tabla tiene ocho columnas y no cabía.
- **Por qué no lo vieron las pruebas:** comprueban el contenido de la página, no cómo se ve.
- **Solución:** en ventanas de menos de 1150 px se juntan las columnas y los botones van uno encima del otro.
- **Comprobado** en el navegador el 15/12/2026: los botones se ven sin mover la barra, y confirmar y rechazar funcionan.

## Errores junto al campo (#65)

| Caso | Resultado esperado |
|---|---|
| Varios campos mal | Salen todos los errores a la vez, cada uno en su campo. |
| Un solo campo mal | Solo se marca ese. |
| Email y documento repetidos | Salen los dos avisos juntos. |
| Registro de usuarios y de propietarios | Funciona igual en los dos y conserva lo escrito, menos la contraseña. |

Verificación del 15/12/2026: 113 pruebas ejecutadas correctamente, sin fallos, errores ni omisiones. BUILD SUCCESS.

Comprobación manual: registro con un email repetido y el DNI 12345678A. Salieron los dos errores a la vez, cada uno debajo de su campo.

## Búsqueda de alojamientos (#4)

Casos de `BusquedaPropiedadesTests` (servicio con H2 aislada) y `BusquedaControllerTests` (MockMvc sin sesión). Las fechas son relativas al día de ejecución para que las pruebas no caduquen. La ocupación reutiliza `ReservaService.estaLibre` (#59 y #60).

| Caso | Entrada | Resultado esperado |
|---|---|---|
| Sin criterios | Destino, tipo y fechas vacíos | Los mismos alojamientos y en el mismo orden que el catálogo. |
| Destino | `  taLAVera ` | Solo los de «Talavera de la Reina», sin distinguir mayúsculas ni espacios. |
| Tipo y combinación | `VIVIENDA`, y `Talavera` + `VIVIENDA` | Solo viviendas; con destino, solo las de ese destino. |
| Sin coincidencias | `Cuenca` | Lista vacía; en la portada, aviso con HTTP 200 y ninguna ficha. |
| Tipo desconocido | `CASTILLO` | «Selecciona un tipo de alojamiento.» |
| Fechas incompletas o incorrectas | Solo entrada, solo salida, salida igual o anterior a la entrada, entrada ayer | Mismos mensajes que la reserva (#60); la portada los muestra con el catálogo completo. |
| Límite inferior | Entrada hoy, una noche | Se acepta. |
| Solape con una reserva del día 10 al 14 | Búsquedas 8–11, 13–16, 11–13, 9–15 y 10–14 | El alojamiento reservado no aparece; los demás sí. |
| **Límite: las fechas solo se tocan** | Búsquedas 14–16 (entrar el día que sale otro) y 8–10 (salir el día que entra otro) | El alojamiento aparece. |
| Estado de la reserva | Pendiente, confirmada y rechazada | Pendiente y confirmada ocupan; rechazada no. |
| Fechas con destino y tipo | Vivienda de Talavera reservada | No aparece en las fechas ocupadas y sí en otras. |
| Portada | Búsqueda por destino, tipo y fechas | Título «Alojamientos encontrados», número de resultados y criterios conservados en el formulario. |

**Defecto deliberado (acuerdo 1 de la retrospectiva S10).** En `ReservaService.estaLibre`, cambiar `salida, entrada` por `salida.plusDays(1), entrada.minusDays(1)`, de modo que tocarse cuente como solape. Resultado (Alberto, 15/12/2026): 126 pruebas, 2 fallos y 1 error, todos en los límites: los dos casos de `incluirAlojamientoCuandoLasFechasSoloSeTocan` y `ReservaServiceTests.sePuedeReservarJustoDespuesDeOtraOEnOtroAlojamiento` (desde la #79, `testSePuedeReservarJustoDespuesDeOtraOEnOtroAlojamiento`), lo que confirma que búsqueda y reserva comparten la regla. Restaurado el código, 126 en verde.

**Limitación.** Las propiedades no tienen periodos de disponibilidad propios; «disponible» significa sin reservas pendientes o confirmadas que coincidan con el periodo.

Verificación del 15/12/2026 (Alberto), sobre `main` con #62: `.\mvnw.cmd clean verify` con 126 pruebas (100 previas y 26 nuevas), 0 fallos, 0 errores, 0 omitidas. BUILD SUCCESS en 25,5 s. Tras traer `main` con #61 (17:36): 135 pruebas (109 previas y 26 nuevas), 0 fallos, 0 errores, 0 omitidas. BUILD SUCCESS en 25,2 s. Tras traer `main` con #63, #64 y #65 (18:18), con las reservas de prueba creadas con `new Pago("PAYPAL")`: 150 pruebas, 0 fallos, 0 errores, 0 omitidas. BUILD SUCCESS en 36,9 s.

## Corrección de las pruebas débiles (#57)

Las nueve pruebas que quedaban pendientes en §7 comprueban ahora el mensaje, prueban una sola cosa o preparan los datos antes del `assertThrows`. Dos se han dividido y se ha añadido la del error de integridad de propietarios (CP-34). Por eso pasan de 150 a 153. No se ha cambiado código de producción.

**Defecto deliberado (acuerdo 1 de la retrospectiva S10).** En `UsuarioService.registrar` se cambió el límite de la contraseña de `> 72` a `> 73`, y se ejecutó `rechazarContrasenaNoValidaAlRegistrar` antes y después de corregirla:

| Prueba | Resultado con el defecto |
|---|---|
| Como estaba | Pasaba. No se veía el fallo. |
| Corregida | Falla, que es lo que tiene que hacer. |

- **Por qué pasaba antes:** con 73 caracteres, el límite de la aplicación ya no saltaba, pero BCrypt también rechaza más de 72 bytes con una `IllegalArgumentException`. La prueba solo miraba ese tipo de excepción y la daba por buena.
- **Por qué falla ahora:** comprueba que el error sale en el campo de la contraseña y con nuestro mensaje.
- **Comando:** `.\mvnw.cmd test "-Dtest=UsuarioServiceTests#rechazarContrasenaNoValidaAlRegistrar"`
- **Restauración:** `git restore` sobre `UsuarioService.java`.

Verificación del 15/12/2026 (Carlos): `.\mvnw.cmd clean verify` con 153 pruebas, 0 fallos, 0 errores y 0 omitidas. BUILD SUCCESS.

## Entrada, página principal y menú (#80)

| Comportamiento | Prueba |
|---|---|
| Sin sesión, `/` muestra iniciar sesión y el enlace para ver alojamientos | `SesionControllerTests.testSinSesionLoPrimeroEsIniciarSesion` |
| Con el rol que no es el de la cuenta, avisa y no entra. Al cambiarlo, entra (2 casos) | `SesionControllerTests.testNoDejaEntrarConElRolQueNoEs` |
| Con la contraseña mal no se dice de qué es la cuenta | `SesionControllerTests.testConLaContrasenaMalNoSeDiceElRol` |
| Tras registrarte como propietario, ya sale elegido | `SesionControllerTests.testTrasRegistrarsePropietarioYaSaleElegido` |
| Sin sesión, en el menú solo sale «Iniciar sesión» | `MenuControllerTests.testSinSesionSoloSaleIniciarSesion` |
| El inquilino ve «Mis reservas» y «Lista de deseos» | `MenuControllerTests.testElInquilinoVeSusReservasYSuLista` |
| El propietario ve «Solicitudes» y «Publicar» | `MenuControllerTests.testElPropietarioVeLasSolicitudesYPublicar` |
| Al buscar, el formulario lleva a los resultados | `MenuControllerTests.testAlBuscarSeBajaALosResultados` |
| El menú sale en todas las páginas a las que lleva, con el enlace a los alojamientos | `MenuControllerTests.testElMenuSaleEnTodasLasPaginasALasQueLleva` |

**Cosas de las que me he dado cuenta al probar la web:** al buscar, la página volvía arriba y parecía que no había pasado nada. Además, al entrar no quedaba claro por dónde empezar. Las pruebas no lo veían porque solo miran el contenido.

**Limitación:** el color y el dibujo según el rol los cambia el CSS, y la página marcada en el menú la pone `menu.js`. Las dos cosas se comprueban a mano en el navegador.

Verificación del 16/12/2026 (Carlos): `.\mvnw.cmd clean verify` con 176 pruebas, 0 fallos, 0 errores y 0 omitidas. BUILD SUCCESS.