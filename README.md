# Plataforma de alquiler de viviendas

Proyecto desarrollado para el laboratorio de Ingeniería del Software II (curso 2026-2027).

## Equipo

Empresa: ForjaBiteCompany

Integrantes:
- Jorge Martín Sánchez
- Alberto José Ramos Fernández
- Alejandro Jiménez García-Oliva
- Diego López Barriocanal
- Carlos Ramos Cabañas

Portavoz:
- Jorge Martín Sánchez

## Objetivo

Desarrollar una plataforma para la gestión de alquiler de viviendas siguiendo un proceso iterativo e incremental de ingeniería del software.

## Publicar y consultar alojamientos (#5)

1. Con la aplicación en marcha, abre http://localhost:8080/propietarios/registro y crea una cuenta de propietario.
2. Al terminar el registro, sale iniciar sesión con la confirmación y **Propietario** ya elegido. Entra con tus credenciales y pulsa **Publicar alojamiento**.
3. Indica título, ubicación, descripción, precio por noche en euros, tipo de alojamiento y modalidad de reserva. Al publicar, el anuncio aparece en la portada.
4. Pulsa **Cerrar sesión**. El anuncio sigue visible para visitantes. En H2 puedes comprobar la relación con `SELECT ID, TITULO, PROPIETARIO_ID FROM PROPIEDADES;`.

### Consultar un inmueble (#14)

En [Últimos alojamientos](http://localhost:8080/alojamientos), pulsa **Ver**. La ficha pública en `/propiedades/{id}` muestra la descripción completa, el tipo, la ubicación, el precio por noche y la modalidad de reserva. **Todos los alojamientos** vuelve al listado. Si el anuncio no existe se muestra un aviso y se devuelve HTTP 404. El catálogo vacío sigue disponible con HTTP 200.

El propietario se obtiene de la sesión y se verifica en la base de datos. Cada anuncio pertenece a un usuario con rol de propietario. Los anuncios duran hasta que se detiene la aplicación. La modalidad expresa la preferencia del propietario. Desde la ficha se puede reservar con pago simulado (#60 y #63), consultar las reservas propias (#62) y guardar el alojamiento en la lista de deseos (#64). El propietario puede gestionar las solicitudes desde la portada (#61). Las fotos quedan pendientes. La búsqueda se explica a continuación.

### Buscar alojamientos (#4)

Encima de [Últimos alojamientos](http://localhost:8080/alojamientos) hay un buscador con **Destino**, **Alojamiento** (todos, viviendas o habitaciones), **Entrada** y **Salida**. Todos los criterios son opcionales y se pueden combinar.

- El destino busca dentro de la ubicación sin distinguir mayúsculas: «talavera» encuentra «Talavera de la Reina».
- Con fechas, solo aparecen los alojamientos libres durante todo el periodo. Ocupan las reservas pendientes y confirmadas, no las rechazadas. Se puede entrar el mismo día que sale otra reserva.
- Las fechas siguen las reglas de la reserva (#60): hay que indicar las dos, la salida debe ser posterior a la entrada y no se admiten días pasados.
- Si no hay resultados se muestra un aviso con HTTP 200. **Ver todos** quita los filtros.

Limitación: los alojamientos no tienen periodos de disponibilidad propios, así que «disponible» significa «sin reservas que coincidan con esas fechas».

## Reservas, pagos y lista de deseos

### Reservar un alojamiento (#59 y #60)

El inquilino debe iniciar sesión, acceder al detalle de un alojamiento y seleccionar las fechas de entrada y salida. La aplicación comprueba la disponibilidad y calcula el importe total según el número de noches y el precio por noche. Antes de enviar el formulario se selecciona un método de pago simulado.

Las reservas inmediatas quedan `CONFIRMADA` y las que necesitan autorización del propietario quedan `PENDIENTE`. Las reservas se guardan en la base de datos con su inquilino, propiedad, fechas, importe y estado.

### Confirmar o rechazar reservas (#61)

El propietario puede consultar las solicitudes pendientes de sus alojamientos desde **Ver solicitudes de reserva** (`/reservas/solicitudes`) y confirmarlas o rechazarlas. Solo puede gestionar solicitudes de sus propios alojamientos. Una solicitud ya resuelta no puede modificarse mediante este flujo. Al rechazarla, las fechas vuelven a quedar disponibles.

### Mis reservas (#62)

El inquilino puede consultar sus reservas desde **Ver mis reservas** (`/reservas`), incluyendo el alojamiento, las fechas, el importe y el estado. Los estados se distinguen mediante texto y color. Solo se muestran las reservas del inquilino autenticado.

### Pagos (#63)

Se permite seleccionar tarjeta de crédito, tarjeta de débito o PayPal. El pago es simulado y no se solicitan ni almacenan datos bancarios. Si el propietario rechaza la solicitud, se registra la devolución simulada. No se realizan cobros ni devoluciones reales.

### Lista de deseos (#64)

El inquilino puede guardar y eliminar alojamientos de su lista de deseos desde la ficha y consultarlos desde `/deseos`. Se evita guardar el mismo alojamiento dos veces para un mismo inquilino.

### Validaciones de formularios (#65)

En el registro de usuarios y propietarios se incorporan mensajes de error junto al campo correspondiente para facilitar la corrección de los datos. Se conservan los datos introducidos salvo la contraseña.

## Encargo y planificación inicial (sesión 1)

El cliente solicita una plataforma de alquiler entre particulares: registro de
inquilinos y propietarios, publicación de viviendas o habitaciones, búsqueda,
reservas inmediatas o solicitudes confirmadas por el propietario, pago y
notificaciones. El encargo también contempla lista de deseos y filtros avanzados.
La búsqueda no exige iniciar sesión. Si una solicitud es rechazada, se devuelve
el pago y se notifica al inquilino. Este párrafo describe el encargo inicial,
no implica que todas sus funcionalidades estén implementadas.

Según la presentación S1, la entrega intermedia es el 21 de octubre de 2026 y la
final el 16 de diciembre de 2026, salvo actualización del profesorado.

El registro persistente de usuarios (#10) ya está implementado e integrado
en `main` mediante la PR #25. La planificación inicial se conserva como
contexto histórico del proyecto; las referencias a implementación o revisión
pendiente corresponden al estado anterior a dicha integración.

- [Planificación y comprobación de S1](docs/session1-review.md).
- [Project del equipo](https://github.com/users/albertojramosf06-source/projects/2).
- [Dudas para el cliente (#15)](https://github.com/albertojramosf06-source/ForjaBiteCompany/issues/15).

## Responsabilidades iniciales

| Área | Responsable | Qué coordina |
|------|-------------|--------------|
| Producto y organización del trabajo | Alberto | Requisitos, criterios de aceptación, priorización de tareas |
| Configuración | Jorge | Repositorio, ramas, versiones, integración |
| Pruebas y verificación | Carlos | Plan de pruebas, ejecución, resultados |
| Calidad | Diego | Criterios de calidad, Sonar, deuda técnica |
| Supervisión de IA | Alex | Revisión del agente, artefactos, decisiones humanas |

Estas responsabilidades rotarán según las necesidades del equipo. Tener una responsabilidad principal no implica trabajar de forma aislada: todos participan y deben comprender el proceso completo.

## Estado

Primer incremento de registro integrado mediante #25 y ampliado mediante
[#36](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/36), revisada por Alex e integrada el 20/10/2026.
La funcionalidad de #36 se conserva en `main`; la reconciliación documental está
integrada mediante [#37](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/37), revisada por Alex.
Ver [base técnica](docs/technical/README.md) para el estado de verificación y
[Plan de Calidad](docs/quality/QUALITY_PLAN.md) para los pendientes reales.

Registro de propietarios (#11): formulario en http://localhost:8080/propietarios/registro.
Usuarios y propietarios se guardan en la misma tabla con su rol. Ver
[decisión de #11](docs/decisions/registro-propietarios.md).

Inicio de sesión (#12): formulario en http://localhost:8080/iniciar-sesion, con
email y contraseña. La contraseña se guarda como hash BCrypt. Ver [decisión de #12](docs/decisions/inicio-sesion.md).
El cierre de sesión invalida la sesión actual.

### Estado de la auditoría final (S10)

El 16/12/2026 se verificó main en f4e07bb tras integrar las PR #79 y #81. Las 176 pruebas pasaron sin fallos, errores ni omisiones.

- Los tres hitos de IA tienen su implementación integrada.
- Registro, inicio y cierre de sesión, publicación, consulta y búsqueda de alojamientos implementados.
- Persistencia, realización y gestión de reservas implementadas.
- Consulta de reservas propias, pagos simulados, lista de deseos y mensajes de error en el registro implementados.
- Las PR #50, #51, #52, #53, #54, #66, #67, #68, #69, #70, #71, #72, #73, #75, #76, #77, #78, #79 y #81 están integradas en main. La #55 se integró en una rama intermedia y su contenido llegó a main mediante la #66. La [#74](https://github.com/albertojramosf06-source/ForjaBiteCompany/pull/74) incorporó la lista de deseos a la rama de pagos y llegó a main con la #73.
- GitHub identifica la rama `main` como protegida. Se mantiene la política de revisión humana antes del merge.
- Verificación de Diego del 15/12/2026 en la rama documental #58: 150 pruebas ejecutadas, sin fallos, errores ni omisiones; `BUILD SUCCESS`. JaCoCo analizó 17 clases. Esta verificación no sustituye la de la versión definitiva de entrega.
- Verificación de Alejandro del 16/12/2026 tras incorporar main a la PR #77: 153 pruebas correctas, 0 fallos, 0 errores y 0 omitidas. BUILD SUCCESS en 46,099 segundos.
- SonarQube registró una cobertura global del 97,8 % y un Quality Gate **Failed** por 352 incidencias nuevas, incluidas 7 bloqueantes. La versión de entrega se identifica con el nombre `v1.0.0`.

Como referencia histórica, la auditoría del 13/12/2026 sobre el commit `ffe1a8a` registró 59 pruebas superadas, cobertura JaCoCo del 96 % de instrucciones y 100 % de ramas, cobertura global SonarQube del 94,9 % y Quality Gate FAILED. La actualización del 14/12/2026 registró la integración de las PR #48 y #56. Estos resultados no corresponden a la versión definitiva.

Los resultados, comprobaciones y limitaciones se recogen en el
[documento de auditoría final S10](docs/auditoria-final-s10.md).
Las métricas definitivas se recogerán en el Plan de Calidad y el Plan de Pruebas.

La aplicación utiliza H2 en memoria y pagos simulados. Las fotografías, la disponibilidad propia de cada alojamiento y las notificaciones externas no forman parte del alcance implementado que se describe aquí.

## Documentación del proyecto

La documentación viva del proyecto se mantiene en:

- [Plan de Gestión de Configuración](docs/plan-gestion-configuracion.md): ramas, revisión e integración.
- [Plan de Calidad](docs/quality/QUALITY_PLAN.md): problemas, deuda y acciones.
- [Plan de Pruebas](docs/testing/TEST_PLAN.md): flujo crítico, casos y pruebas implementadas.
- [Ficha AI-01](docs/ai/AI-01-hito-funcional.md): Hito 1, funcionalidad.
- [Ficha AI-02](docs/ai/AI-02-hito-pruebas-verificacion.md): Hito 2, pruebas y verificación.
- [Ficha AI-03](docs/ai/AI-03-hito-mantenimiento-calidad.md): Hito 3, mantenimiento y calidad.
- [Registro de uso de IA](AI_USAGE.md).
- [Planificación y dependencias](docs/planificacion.md): iteraciones, grafo de dependencias, dudas de la #15 y siguiente incremento.
- [Modelo del registro](docs/diagrams/registro-usuarios.md), [decisiones de #10](docs/decisions/registro-usuarios.md), [decisión de #11](docs/decisions/registro-propietarios.md) y [decisión de #12](docs/decisions/inicio-sesion.md).
- [Modelo actualizado de entidades](docs/diagrams/modelo-entidades.md).
- [Decisiones sobre propiedades y reservas](docs/decisions/propiedades-y-reservas.md).
- [Auditoría final S10](docs/auditoria-final-s10.md) y [retrospectiva S10](docs/retrospectiva-s10.md).

- [`docs/technical/`](docs/technical/README.md): base técnica y dependencias.
- [`docs/diagrams/`](docs/diagrams/README.md): diagramas y modelos.
- [`docs/decisions/`](docs/decisions/README.md): decisiones relevantes.

## Construcción y ejecución

### Requisitos

- Java 17

### Clonar el repositorio

Desde la terminal en orden uno por uno:

```powershell
git clone https://github.com/albertojramosf06-source/ForjaBiteCompany.git

cd ForjaBiteCompany
code .

git status
git remote -v
git branch
git pull --ff-only
```

### Construcción, verificación y ejecución

Desde la raíz del repositorio:

```powershell
.\mvnw.cmd clean verify
```

### Ejecución

```powershell
.\mvnw.cmd spring-boot:run
```

### Ver

http://localhost:8080/

### Parar

Ctrl + C

### Pruebas (S6)

Ejecutar solo las pruebas:

```powershell
.\mvnw.cmd test
```

Ejecutar las pruebas y la verificación completa:

```powershell
.\mvnw.cmd verify
```

Flujos con pruebas: registro de usuarios (#10), registro de propietarios (#11), inicio y cierre de sesión (#12), publicación y consulta de alojamientos, búsqueda, persistencia de reservas, disponibilidad, realización y gestión de reservas, consulta de reservas propias, pagos simulados y lista de deseos. Casos, pruebas implementadas, defecto deliberado y pendientes en el [Plan de Pruebas](docs/testing/TEST_PLAN.md).

Limitación: las pruebas web usan MockMvc, sin navegador; las interacciones con JavaScript, incluido el selector de documento, requieren comprobación adicional en el navegador.

### Dependencias Principales

- spring-boot-starter-webmvc → aplicación web con Spring MVC: controladores y peticiones HTTP.
- spring-boot-starter-thymeleaf → vistas HTML mediante plantillas Thymeleaf.
- spring-boot-starter-webmvc-test → soporte para pruebas de Spring MVC.
- spring-boot-starter-thymeleaf-test → soporte para pruebas de Thymeleaf.
- spring-boot-starter-data-jpa → persistencia de entidades Java mediante repositorios JPA.
- h2 → base de datos embebida para las pruebas y el laboratorio.
- spring-boot-h2console → consola web para consultar la base de datos H2.
- spring-security-crypto → almacenar hashes de contraseñas con BCrypt (#12).

### Base de datos de laboratorio (S4)

Formularios de registro: http://localhost:8080/usuarios/registro y http://localhost:8080/propietarios/registro (#11).

Ambos registros vuelven al inicio tras guardar la cuenta. La confirmación aparece una vez y el registro no inicia sesión automáticamente. Si hay un error, el formulario conserva los datos salvo la contraseña. El navegador debe aceptar las cookies de sesión. Así se evita que Tomcat añada `;jsessionid` a la URL en la primera redirección.
Inicio de sesión: http://localhost:8080/iniciar-sesion (#12).
Registro ampliado e integrado mediante #36: requiere email, nombre, apellidos y
DNI español o pasaporte. Para pasaportes se selecciona país emisor. Email y
número de documento se normalizan; se rechazan duplicados y datos inválidos en
el servidor. El DNI comprueba letra de control; el pasaporte solo tiene validación
básica, sin comprobar autenticidad. Ver [reglas y límites](docs/decisions/registro-usuarios.md).
Evidencia del Hito 1: [AI-01](docs/ai/AI-01-hito-funcional.md).

La configuración actual utiliza H2 en memoria. Tras ejecutar
`.\mvnw.cmd spring-boot:run`, abrir http://localhost:8080/h2-console/.

- Driver: `org.h2.Driver`.
- JDBC URL: `jdbc:h2:mem:rentaldb`.
- Usuario: `sa`.
- Contraseña: vacía.

La base de datos solo existe durante la ejecución; sus datos se pierden al parar
la aplicación. Esta configuración es para el laboratorio, no para producción.
La entidad `domain/Usuario.java` genera la tabla `usuarios` con id, email,
nombre, apellidos, tipo_documento, pais_emisor, numero_documento, rol y contrasena (hash BCrypt).
El formulario llama al servicio y este al repositorio.

El modelo actual contiene las tablas `usuarios`, `propiedades`, `reservas`, `pagos` y `deseos`. En la consola se pueden comprobar los datos de laboratorio con estas consultas:

```sql
SELECT ID, ROL FROM USUARIOS;
SELECT ID, TITULO, PROPIETARIO_ID FROM PROPIEDADES;
SELECT * FROM RESERVAS;
SELECT * FROM PAGOS;
SELECT * FROM DESEOS;
```

En `application.properties`, `spring.jpa.hibernate.ddl-auto=update` permite a
Hibernate actualizar las tablas a partir de las entidades cuando existan;
`spring.jpa.show-sql=true` muestra las consultas SQL en la terminal, y
`spring.h2.console.enabled=true` habilita la consola web.
`DB_CLOSE_ON_EXIT=FALSE` desactiva el cierre automático de H2 al salir de la JVM;
no conserva los datos después de detenerla.

### Git

```powershell
git config --global user.name "Tu nombre y apellidos"
git config --global user.email "Tu correo de GitHub"
git status
git add ruta/del/archivo-revisado
git commit -m "Describe los cambios"
git push
git pull --ff-only
```

### Sincronización del repositorio local con GitHub

Antes de comenzar una nueva tarea, la rama `main` local debe estar actualizada respecto a `origin/main` y no debe contener cambios pendientes.

#### Flujo habitual

Para actualizar la copia local:

```powershell
git checkout main
git pull --ff-only
git status
```

El resultado esperado es:

```text
On branch main
Your branch is up to date with 'origin/main'.

nothing to commit, working tree clean
```

A partir de este punto se puede crear una nueva rama asociada a la tarea o issue correspondiente.

#### Si `main` diverge o hay trabajo pendiente

No forzar la sincronización. `git pull --ff-only` se detiene si necesita mezclar
historias; ese resultado no borra trabajo. Primero inspeccionar:

```powershell
git status
git diff
git diff --staged
git fetch origin
git log --oneline --left-right main...origin/main
```

Una rama de respaldo conserva commits, pero no guarda cambios sin commit ni
archivos nuevos. Para conservar modificaciones, preparar en una rama de trabajo
un commit con los archivos revisados o guardar una copia fuera del repositorio;
no incluir automáticamente capturas, PDF, credenciales ni respaldos personales.

Después, revisar los commits distintos con el equipo y decidir cómo integrar o
recuperar el trabajo. No usar `reset --hard` ni push forzado como paso de esta guía.
Si no está claro qué hay que conservar, detenerse antes de modificar el historial.

#### Regla de trabajo

No se debe desarrollar directamente sobre `main`.

El flujo de trabajo será:

1. Actualizar `main`.
2. Seleccionar una issue o tarea.
3. Crear una rama desde `main` actualizada.
4. Realizar cambios acotados.
5. Revisar los cambios.
6. Hacer commit.
7. Hacer push de la rama.
8. Crear una Pull Request.
9. Realizar la revisión humana por otro integrante.
10. Integrar mediante merge.
11. Actualizar nuevamente `main` en local.

#### Actualizar el repositorio local después de un cambio en GitHub

Si el cambio realizado en GitHub solo afecta al Project, por ejemplo:

- Mover una issue a `In progress`.
- Cambiar la prioridad.
- Asignar un responsable.
- Crear o editar una issue.

No es necesario hacer nada en local, porque no se han modificado archivos del repositorio.

Si se han modificado archivos en GitHub o se ha hecho merge de una Pull Request a `main`, se debe actualizar la copia local con:

```powershell
git checkout main
git pull --ff-only
git status
```

Después de esto, los archivos modificados en GitHub estarán también actualizados en la carpeta local.

#### Flujo recomendado antes de empezar una nueva tarea

Antes de crear una nueva rama:

```powershell
git checkout main
git pull --ff-only
git status
```

Cuando `main` esté actualizada y el árbol de trabajo esté limpio, se crea la rama correspondiente a la tarea:

```powershell
git checkout -b tipo/numero-descripcion
```

Ejemplos:

```text
feat/12-search-availability
fix/21-invalid-date-validation
docs/13-update-maven-readme
refactor/30-reservation-service
```

Formato recomendado:

```text
<tipo>/<issue>-descripcion-corta
```

#### Flujo después de hacer merge de una Pull Request

Cuando una Pull Request haya sido revisada y fusionada en `main`:

```powershell
git checkout main
git pull --ff-only
```

Si la rama local ya no se necesita:

```powershell
git branch -d nombre-de-la-rama
```

El objetivo es que `main` local vuelva a coincidir con `origin/main` antes de empezar una nueva tarea.