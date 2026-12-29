# control-presencia

Proyecto extraordinario de Ingeniería de Software II (GII, ULPGC).

## Objetivo

El objetivo de este proyecto es desarrollar un sistema de control de presencia: registrar entradas y salidas, definir
horarios y consultar si cada persona cumple el suyo. Cualquier persona se registra y puede crear una organización (en
la que es administradora) o pertenecer a las de otros, con un rol distinto en cada una: administrador, responsable o
empleado. El administrador define los horarios y los asigna; la gente ficha con un código de seis dígitos, tecleado o
leído como QR; y el sistema compara los fichajes con el horario para decir quién está presente, quién falta, cuánto se
ha trabajado, los retrasos y las salidas anticipadas.

Tipos de horario implementados: **corrido**, **partido**, **turnos** y **guardia** de 24 horas, más **excepciones**
(festivos y cambios puntuales, para todos o para una persona). Cada uno tiene su propia clase de reglas.

El sistema está dividido en piezas independientes con contratos explícitos entre ellas:

- **Frontend web**: HTML y JavaScript (módulos ES, sin framework), servido por nginx. Incluye el fichaje, la consulta
  y la administración de horarios.
- **Aplicación de escritorio** (`clock-app`, Java Swing): fichaje y lector de QR con la cámara.
- **nginx**: además de servir la web, actúa de pasarela. Reparte las peticiones a cada servicio y comprueba la sesión
  antes de dejarlas pasar.
- **Ocho microservicios** en Java con Javalin: `register`, `login`, `organization`, `schedule`, `clock`, `presence`,
  `employee` y `analytics`. Cada uno usa MySQL con su propia cuenta y permisos mínimos. Las contraseñas se guardan
  con bcrypt.
- **Data lake**: siete servicios escriben sus eventos en ficheros JSONL de solo añadir, y `analytics-service` los
  proyecta a tablas MySQL (*marts*) para los resúmenes mensuales.

El backend sigue una arquitectura hexagonal: dominio y casos de uso en el centro, puertos definidos por la aplicación
y adaptadores para HTTP, persistencia y el resto del mundo exterior. Todo el sistema se levanta con Docker Compose.

## Índice

- Cómo compilar y ejecutar
- Servicios y puertos
- Configuración y datos
- Tipos de horario
- Arquitectura de sistemas
- Arquitectura hexagonal del backend
- Arquitectura hexagonal ligera del frontend
- Diagramas
- Contrato de comunicación
- Modelo de datos
- Ideas propias
- Tests
- Verificación realizada
- Límites conocidos
- Capturas del proyecto
- Dependencias y versión de JDK
- Estructura de la entrega

## Cómo compilar y ejecutar

**Requisitos:** Docker Desktop (o Docker con Compose v2) en marcha. Para el sistema y la web no hace falta nada más,
porque los servicios se compilan dentro de Docker. La aplicación de escritorio necesita además **JDK 27** y **Maven**
(el del plugin de IntelliJ IDEA o uno en el `PATH`).

### Arranque con el lanzador (Windows)

Doble clic en **`start.cmd`** desde el Explorador de archivos. El lanzador:

1. Comprueba que Docker responde.
2. Crea el fichero `.env` a partir de `.env.example` si no existe (con contraseñas de ejemplo, válidas para uso local).
3. Construye y arranca todos los contenedores, y carga los datos de demostración.
4. Compila la aplicación de escritorio y registra, solo para tu usuario, el enlace que la abre desde la web.
5. Espera a que la API responda y abre **http://localhost:8080** en el navegador.

La primera vez tarda varios minutos, porque compila los ocho servicios y pasa sus tests. Se puede ejecutar tantas
veces como se quiera. Para parar, doble clic en **`stop.cmd`**: se detienen los contenedores y los datos se conservan.

### Arranque manual (cualquier sistema)

```bash
cp .env.example .env          # en PowerShell: Copy-Item .env.example .env
docker compose up -d --build
```

Después, abrir **http://localhost:8080**. Para parar: `docker compose stop`.

> `docker compose down -v` borra también los volúmenes, es decir, la base de datos y el historial de eventos.

### Aplicación de escritorio

En Windows, doble clic en **`clock-in.cmd`** (con el sistema levantado). Se compila la primera vez. Para que la web
pueda abrirla (botón **Leer QR**), ejecutar una vez **`enable-clock-button.cmd`**; `start.cmd` ya lo hace.

Por defecto se conecta a `http://127.0.0.1:8080/api`; se puede cambiar con la variable `API_URL`.

### Datos de demostración

El contenedor `seed` crea por la API, como lo haría un usuario, la organización **Empresa Demo** con seis personas
ficticias, sus fichas de empleado, los cuatro horarios asignados, un festivo y una incidencia. Si ya existen, no hace
nada. La contraseña de todas es `DEMO_PASSWORD` (en `.env.example`: `cambiame123`). Se entra con el DNI o el correo.

| DNI | Persona | Rol | Horario |
|---|---|---|---|
| `20000001Y` | Alicia Administradora | Administrador | Oficina (corrido) |
| `20000002F` | Ramon Responsable | Responsable | Oficina (corrido) |
| `20000003P` | Olga Oficina | Empleado | Oficina (corrido) |
| `20000004D` | Rafa Restaurante | Empleado | Restaurante (partido) |
| `20000005X` | Tania Turnos | Empleado | Hospital (turnos) |
| `20000006B` | Gael Guardias | Empleado | Hospital (guardia) |

La demostración no crea fichajes pasados, porque la hora de un fichaje la pone siempre el servidor.

### Probar un fichaje

1. Entrar como `20000001Y`, elegir **Empresa Demo** y abrir **Código de fichaje**.
2. En otra pestaña o ventana privada, entrar como `20000003P` y abrir **Fichar**.
3. Teclear el código (o pulsar **Leer QR**) y marcar la entrada. El código caduca a los 60 segundos.
4. Consultar el resultado en **Mi jornada**; quien administra lo ve en **Mi equipo** y en **Resumen**.

## Servicios y puertos

| Servicio | Acceso desde el equipo | Puerto interno | Notas |
|---|---|---|---|
| Web y API (nginx) | http://localhost:8080 | 80 | Única entrada del sistema; la API cuelga de `/api/` |
| MySQL | `127.0.0.1:3306` | 3306 | Solo accesible desde el propio equipo |
| Adminer | http://localhost:8081 | 8080 | Cliente web de MySQL, solo para depurar |
| `register-service` | no publicado | 8082 | Alta de personas |
| `login-service` | no publicado | 8083 | Sesiones |
| `organization-service` | no publicado | 8084 | Organizaciones y roles |
| `schedule-service` | no publicado | 8085 | Horarios, asignaciones y excepciones |
| `clock-service` | no publicado | 8086 | Códigos y fichajes |
| `presence-service` | no publicado | 8087 | Estado diario e incidencias |
| `employee-service` | no publicado | 8088 | Fichas de empleado |
| `analytics-service` | no publicado | 8089 | Resúmenes a partir del data lake |

La aplicación de escritorio abre además el puerto `127.0.0.1:47613` mientras lee un QR, para entregar el código a la web.

## Configuración y datos

- Las contraseñas de MySQL se leen del fichero `.env`, que no se versiona. `.env.example` trae valores de ejemplo
  (`cambiame`): sirven para probar en local, pero hay que cambiarlos en cualquier otro uso. Si ya existe el volumen de
  MySQL, cambiarlas no tiene efecto hasta borrarlo con `docker compose down -v`.
- Los scripts de `mysql/init/` crean las tablas y las cuentas solo cuando el volumen de MySQL está vacío.
- Los datos se guardan en dos volúmenes de Docker: `mysql_data` (base de datos) y `datalake-data` (eventos). Sobreviven
  a `stop.cmd`, a `docker compose down` y a reiniciar el equipo.
- Cada servicio se configura con variables de entorno: `PORT`, `DB_URL`, `DB_USER`, `DB_PASSWORD`, `LAKE_DIR` y, según
  el servicio, `ORGANIZATION_URL`, `CLOCK_URL`, `SCHEDULE_URL` y `TIME_ZONE` (por defecto `Atlantic/Canary`, igual que en `clock-service`).
- Los registros de cada servicio salen por consola (`docker compose logs <servicio>`) y se guardan en la carpeta `logs/`,
  un fichero por servicio y día.

## Tipos de horario

Un horario es una plantilla reutilizable. Se asigna a una o varias personas a la vez: por **periodo** (desde-hasta) o
por **día** concreto. Cada tipo tiene una clase que implementa `ScheduleRule` y decide qué tramos son válidos, qué
asignación admite y qué se espera cada día.

| Tipo | Regla | Ejemplo de la demostración | Tramos válidos | Asignación |
|---|---|---|---|---|
| Corrido (`CONTINUOUS`) | `ContinuousRule` | Oficina, lunes a viernes 08:00–15:00 | Uno, con días de la semana | Por periodo |
| Partido (`SPLIT`) | `SplitRule` | Restaurante, martes a sábado 10:00–14:00 y 17:00–21:00 | Dos o más, sin solapes ni cruzar medianoche | Por periodo |
| Turnos (`SHIFTS`) | `ShiftRule` | Hospital: mañana 07–15, tarde 15–23, noche 23–07 | Turnos con nombre distinto, sin días fijos | Por día, indicando el turno |
| Guardia (`ON_CALL`) | `OnCallRule` | Hospital: 24 horas desde las 08:00 | Uno de 24 horas | Por día |

**Excepciones.** Sustituyen los tramos de un día (sin tramos, es un festivo o un día libre). La prioridad es:
excepción personal, después excepción general (solo afecta a quien trabaja ese día) y por último el horario.

**Cálculo de presencia** (`presence-service`):

- Un turno que cruza la medianoche pertenece al día en que empieza.
- Hay un margen de **10 minutos**; superado, el retraso se cuenta desde el inicio del tramo.
- La salida anticipada se calcula cuando el tramo ha terminado; un tramo sin fichar cuenta entero. Si la primera
  entrada del día llega cuando el tramo ya ha acabado, el tramo cuenta entero como retraso.
- Las horas trabajadas son la suma de las parejas entrada-salida.
- Estados del día: `NOT_STARTED`, `ABSENT`, `PRESENT`, `PENDING_EXIT`, `MISSING_EXIT` (una hora después del fin del
  tramo sin fichar la salida) y `NOT_SCHEDULED`.
- Tipos de incidencia: `JUSTIFIED_ABSENCE`, `JUSTIFIED_DELAY`, `MISSING_CLOCK_OUT` y `OTHER`.

## Arquitectura de sistemas

### Componentes

```mermaid
flowchart LR
    W["Navegador<br/>(HTML + JS)"] -->|HTTP| N["nginx :8080<br/>web y pasarela"]
    D["clock-app<br/>(Swing)"] -->|HTTP| N

    N -->|"/api/register"| RS[register]
    N -->|"/api/login · /api/logout"| LS[login]
    N -. "auth_request: GET /session" .-> LS
    N -->|"con sesión"| OS[organization]
    N -->|"con sesión"| SS[schedule]
    N -->|"con sesión"| CS[clock]
    N -->|"con sesión"| PS[presence]
    N -->|"con sesión"| ES[employee]
    N -->|"con sesión"| AS[analytics]

    SS -->|rol| OS
    CS -->|rol| OS
    ES -->|rol| OS
    PS -->|rol| OS
    AS -->|rol| OS
    PS -->|fichajes| CS
    PS -->|tramos| SS

    RS & LS & OS & SS & CS & PS & ES & AS --> DB[("MySQL")]
    RS & LS & OS & SS & CS & PS & ES -->|eventos| DL[("data lake<br/>JSONL")]
    DL -->|"solo lectura"| AS
```

| Componente | Tecnología | Responsabilidad |
|---|---|---|
| **Frontend web** | HTML y JavaScript | Fichaje, consulta y administración |
| **clock-app** | Java 27, Swing | Fichaje de escritorio y lector de QR |
| **nginx** | `nginx:stable` | Sirve la web, reparte las peticiones y comprueba la sesión |
| **Ocho servicios** | Java 27, Javalin | Una capacidad de negocio cada uno |
| **MySQL** | `mysql:8.4` | Una cuenta por servicio con permisos mínimos |
| **Data lake** | Volumen de Docker | Eventos, de solo añadir |

### Cómo se identifica a la persona

El cliente nunca envía su identidad: la decide el servidor a partir de la sesión.

1. Al iniciar sesión, `login-service` devuelve un token aleatorio. El cliente lo manda en cada petición con la cabecera
   `Authorization: Bearer <token>`.
2. Antes de reenviar una petición protegida, nginx hace una subpetición interna `GET /session` a `login-service`
   (`auth_request`). Si el token no es válido o ha caducado, responde `401` y la petición no llega al servicio.
3. Si es válido, nginx añade la cabecera `X-Person-Id`, **sobrescribiendo** cualquiera que envíe el cliente.
4. El rol depende de la organización: cada servicio lo pide a `organization-service` por una ruta `/internal`, que
   nginx no expone, y aplica sus propias reglas de permisos.

## Arquitectura hexagonal del backend

Cada servicio separa su código en dos capas con una única regla: **las dependencias apuntan hacia dentro**.

- **`application`** contiene el dominio, los casos de uso y los puertos. No conoce ningún framework, ni HTTP, ni bases
  de datos, ni ficheros.
- **`infrastructure`** contiene los adaptadores, que implementan los puertos o traducen el mundo exterior (HTTP, MySQL,
  ficheros, bcrypt, reloj) a lo que entiende la aplicación.
- **`Main`** (con `Settings` y `Assembly`) es el único sitio donde se crean los adaptadores y se conectan con los casos
  de uso.

```mermaid
flowchart LR
    http["Adaptador de entrada: Javalin"] --> uc
    subgraph app["application"]
        uc["Casos de uso"] --> dom["Modelo y reglas del dominio"]
        uc --> ports["Puertos"]
    end
    adapters["Adaptadores de salida: MySQL, data lake, HTTP, reloj"] -.->|implementan| ports
```

### `schedule-service` en detalle

Es el núcleo del dominio: responde a la pregunta "¿qué tramos se esperan de la persona P el día D?".

| Capa | Paquete | Contenido |
|---|---|---|
| Modelo | `application.model` | `Schedule`, `TimeSlot`, `ScheduleType`, `ScheduleException`; `Assignment` (`PeriodAssignment`, `DayAssignment`); eventos `ScheduleEvent` |
| Reglas | `application.domain.rules` | `ScheduleRule` y sus cuatro implementaciones, `ScheduleRules` (elige la regla según el tipo), `AssignmentRules`, `ExpectedSlotsRules`, `ScheduleAccessRules` |
| Errores de dominio | `application.domain.exception` | `ScheduleRuleViolation` y sus casos (solape, tramos no válidos, turno inexistente...) |
| Casos de uso | `application.usecase` | Definir, listar, asignar, añadir excepción, borrar asignación y excepción, y consultar tramos esperados |
| Entrada y apoyo | `application.usecase.input` y `.support` | Lectores que validan la entrada, vistas y traducción de errores a códigos HTTP |
| Puertos | `application.ports` | Persistencia, directorio de roles, eventos, serialización y reloj |
| Adaptadores | `infrastructure.adapters` | Javalin, MySQL, data lake y cliente HTTP de `organization-service` |

El modelo no importa nada de las reglas, los puertos ni la infraestructura; y los casos de uso nunca dependen de
Javalin.

### Puertos y adaptadores

| Puerto (`application.ports`) | Adaptador | Para qué |
|---|---|---|
| `UseCase.Input` (entrada) | `JavalinInput` y similares | Traducir una petición HTTP a los parámetros del caso de uso |
| `...Store` (`ScheduleStore`, `PunchStore`, `IncidentStore`...) | `MySql...Store` | Persistencia |
| `MembershipDirectory` | `HttpMembershipDirectory` | Preguntar a `organization-service` el rol de una persona |
| `PunchDirectory`, `ExpectedSlotsDirectory` | `HttpPunchDirectory`, `HttpExpectedSlotsDirectory` | `presence-service` pide fichajes y tramos a los otros servicios |
| `EventPublisher` / `EventListener` | `SimpleEventPublisher`, `DataLakeEventListener` | Observer y data lake |
| `EventLog` | `FileEventLog` | `analytics-service` lee el data lake |
| `Serializer`, `Deserializer` | Clases de `serializer/` y `deserializer/` (Gson) | JSON; el dominio no conoce Gson |
| `PasswordHasher`, `PasswordVerifier` | Adaptadores de BCrypt | Contraseñas |
| `TokenGenerator`, `CodeGenerator` | Generadores con `SecureRandom` | Token de sesión y código de fichaje |
| `Clock` | `SystemClock` | Hora actual, sustituible en los tests |

### Frontera con HTTP

Cada caso de uso implementa la interfaz `UseCase`: recibe un `Input` (una función que devuelve un parámetro por nombre)
y devuelve un `Output` (código de estado y cuerpo). El caso de uso no sabe que existe HTTP. La validación de lo que
manda el usuario se hace en los casos de uso y en los lectores de entrada, no en el modelo.

### Patrón Observer

Cada servicio que genera hechos relevantes tiene un `EventPublisher`. Los casos de uso publican un evento después de
guardar, y `DataLakeEventListener` lo añade al data lake.

### Sustituir un adaptador por un doble de prueba

Los tests de los casos de uso no usan MySQL ni HTTP: los almacenes y directorios se sustituyen por dobles en memoria, y
el reloj por una función con una hora fija. Así se prueban retrasos, caducidades y turnos de noche sin esperar.

### Servicios y sus dependencias

| Servicio | Base de datos | Llama a |
|---|---|---|
| `register`, `login`, `organization` | Sí | — |
| `schedule`, `clock`, `employee` | Sí | `organization` |
| `presence` | Solo incidencias | `organization`, `clock`, `schedule` |
| `analytics` | Solo marts | `organization`; lee el data lake |

No hay dependencias circulares ni código compartido entre servicios.

## Arquitectura hexagonal ligera del frontend

La interfaz es el adaptador de entrada, la lógica de presentación está en el centro y la comunicación con el backend
queda en adaptadores que `main.js` crea e inyecta en las pantallas.

| Carpeta (`frontend/js/`) | Papel | Contenido |
|---|---|---|
| `ui/` | Pantallas y eventos del navegador | `views/` (entrada, menú, fichar, jornada, horario, ficha, equipo, resumen, código, horarios, personas), controles y mensajes |
| `application/` | Lógica sin DOM ni red | Sesión, personas, calendario, formularios de horario, parejas entrada/salida, CSV, QR, secciones por rol |
| `adapters/http/` | Comunicación con el backend | Un adaptador por área sobre `httpRequest` |
| `adapters/local/` | Aplicación de escritorio | `qrReader` |
| `adapters/browser/` | Almacenamiento | `sessionStore` (`sessionStorage`) |
| `main.js` | Composición | Crea los adaptadores y decide la pantalla según la ruta y el rol |

El menú solo muestra las secciones del rol, pero **el permiso lo comprueba siempre el backend**.

## Diagramas

**[Ver los diagramas del proyecto](docs/diagrams/README.md)**: arquitectura general y un diagrama por capas de cada servicio y por
la aplicación de escritorio.

## Contrato de comunicación

Todas las rutas cuelgan de `/api/`. Las respuestas son JSON y los errores tienen la forma `{"error": "mensaje"}`. Las
peticiones `GET` mandan los parámetros en la URL y las `POST`/`PUT` como formulario. Las fechas van como `AAAA-MM-DD`,
las horas como `HH:MM` y los identificadores son UUID.

Errores comunes a las rutas protegidas: `400` dato ausente o mal formado · `401` sin sesión válida · `403` no eres
miembro de la organización o tu rol no lo permite (en las rutas de miembros, no ser miembro devuelve `404`). En las tablas, **A** = administrador, **R** = responsable,
**Todos** = cualquier miembro, y "propio o A/R" = cada uno lo suyo, y administrador o responsable lo de cualquiera.

**Cuentas**

| Método y ruta | Parámetros | Respuesta correcta | Errores |
|---|---|---|---|
| `POST /api/register` | `dni`, `name`, `email`, `password` | `201` `{"id"}` | `400` · `409` DNI o correo ya registrados |
| `POST /api/login` | `identifier` (DNI o correo), `password` | `200` `{"token", "personId"}` | `400` · `401` credenciales incorrectas |
| `POST /api/logout` | cabecera `Authorization` | `200` `{"status"}` | `401` |

El `dni` son 8 números y la letra de control que les corresponde (se admite en minúscula), y la contraseña tiene un
mínimo de 8 caracteres y un máximo de 72 bytes.

**Organizaciones** (`{o}` = `/api/organizations/{organizationId}`)

| Método y ruta | Quién | Parámetros | Respuesta correcta | Errores |
|---|---|---|---|---|
| `POST /api/organizations` | Cualquiera | `name` | `201` `{"organizationId"}` | `409` nombre repetido |
| `GET /api/organizations` | Cualquiera | — | `200` lista `{organizationId, name, role}` | — |
| `GET {o}/members` | Todos | — | `200` lista `{personId, role, joinedAt}` | `404` no eres miembro |
| `POST {o}/members` | A | `dni`, `role` | `201` `{organizationId, memberId, role}` | `404` persona o miembro · `409` ya es miembro o hay 2 administradores |
| `PUT {o}/members/{memberId}/role` | A | `role` | `200` `{organizationId, memberId, role}` | `404` · `409` límite de administradores |
| `DELETE {o}/members/{memberId}` | A | — | `200` `{}` | `404` · `409` último administrador |

`role` es `ADMIN`, `MANAGER` o `EMPLOYEE`.

**Horarios**

| Método y ruta | Quién | Parámetros | Respuesta correcta | Errores |
|---|---|---|---|---|
| `POST {o}/schedules` | A | `name`, `type`, `days`, `slots` | `201` `{"scheduleId"}` | `400` tramos no válidos · `409` nombre repetido |
| `GET {o}/schedules` | Todos | — | `200` lista de horarios | — |
| `POST {o}/schedules/{scheduleId}/assignments` | A | `assignments` | `201` `{"assignmentIds"}` | `400` · `404` · `409` solape |
| `DELETE {o}/assignments/{assignmentId}` | A | — | `200` `{"assignmentId"}` | `404` |
| `POST {o}/exceptions` | A | `date`, `slots`, `assigneeId` (opcional) | `201` `{"exceptionId"}` | `400` · `404` |
| `DELETE {o}/exceptions/{exceptionId}` | A | — | `200` `{"exceptionId"}` | `404` |
| `GET {o}/people/{personId}/assignments` | propio o A/R | — | `200` lista de asignaciones | — |
| `GET {o}/people/{personId}/expected-slots` | propio o A/R | `date` | `200` `{personId, date, slots}` | — |

`days`, `slots` y `assignments` son listas JSON dentro de un campo del formulario:

```
type=SPLIT
days=["MONDAY","TUESDAY"]
slots=[{"start":"10:00","end":"14:00"},{"start":"17:00","end":"21:00"}]
assignments=[{"personId":"…","from":"2027-01-01","to":"2027-01-31"}]        (corrido y partido)
assignments=[{"personId":"…","date":"2027-01-01","shift":"Noche"}]          (turnos; guardia sin "shift")
```

**Fichajes**

| Método y ruta | Quién | Parámetros | Respuesta correcta | Errores |
|---|---|---|---|---|
| `POST {o}/codes` | A, R | — | `201` `{code, expiresAt}` | `403` |
| `POST {o}/punches` | Todos (fichan lo suyo) | `code`, `type` (`IN`/`OUT`), `origin` (`CODE`/`QR`) | `201` `{punchId, personId, type, origin, occurredAt}` | `400` código incorrecto o caducado · `409` ya habías entrado, o salida sin entrada |
| `GET {o}/people/{personId}/status` | propio o A/R | — | `200` `{personId, present, since}` | — |
| `GET {o}/people/{personId}/punches` | propio o A/R | `from`, `to` | `200` lista de fichajes | — |

**Presencia e incidencias**

| Método y ruta | Quién | Parámetros | Respuesta correcta | Errores |
|---|---|---|---|---|
| `GET {o}/people/{personId}/report` | propio o A/R | `date` | `200` `{personId, date, status, expectedMinutes, workedMinutes, delayMinutes, earlyDepartureMinutes}` | — |
| `GET {o}/people/{personId}/reports` | propio o A/R | `from`, `to` (máximo 31 días) | `200` lista de informes diarios | `400` periodo no válido |
| `POST {o}/people/{personId}/incidents` | A, R | `date`, `type`, `description` | `201` con la incidencia | `400` fecha futura · `404` la persona no es miembro |
| `GET {o}/people/{personId}/incidents` | propio o A/R | `from`, `to` | `200` lista de incidencias | — |

**Fichas y resúmenes**

| Método y ruta | Quién | Parámetros | Respuesta correcta | Errores |
|---|---|---|---|---|
| `GET {o}/employees` | A, R | — | `200` lista de fichas | — |
| `GET {o}/employees/{personId}` | propio o A/R | — | `200` ficha (el DNI solo lo ven A y la propia persona) | `404` |
| `PUT {o}/employees/{personId}` | A | `position`, `employeeNumber` (opcional), `workplace`, `contractType`, `hireDate` | `200` ficha | `404` · `409` número de empleado repetido |
| `GET {o}/analytics` | A, R | `from`, `to` (máximo 366 días) | `200` `{attendance, activity, incidents}` | `400` |

El **número de empleado** se asigna solo (`E-001`, `E-002`… en cada organización) si se deja vacío; también se puede
escribir uno propio. Al editar una ficha sin indicarlo, se conserva el que tenía.

## Modelo de datos

| Concepto | Dónde se guarda |
|---|---|
| Persona, credenciales y sesión | `users`, `credentials`, `sessions` |
| Organización y membresía con rol | `organizations`, `memberships` |
| Horario, asignación y excepción | `schedules`, `schedule_assignments`, `schedule_exceptions` (tramos en JSON) |
| Fichaje y código | `punches`, `clock_codes` |
| Incidencia | `incidents` |
| Ficha de empleado | `employees` |
| Resúmenes | `attendance_mart`, `activity_mart`, `incident_mart`, `processed_events` |
| Eventos | Data lake, un fichero JSONL por servicio y día (UTC) |

Las guardias y los turnos no son tablas aparte: son tipos de horario con asignaciones por día.

```mermaid
erDiagram
    users ||--|| credentials : tiene
    users ||--o{ sessions : abre
    users ||--o{ memberships : pertenece
    organizations ||--o{ memberships : agrupa
    organizations ||--o{ schedules : define
    schedules ||--o{ schedule_assignments : "se asigna"
    users ||--o{ schedule_assignments : recibe
    organizations ||--o{ schedule_exceptions : marca
    organizations ||--o{ clock_codes : genera
    users ||--o{ punches : ficha
    users ||--o{ incidents : acumula
    users ||--o{ employees : "tiene ficha"
```

- `users` no lleva rol: el rol está en `memberships`, por organización.
- Los datos de la persona y su secreto están en tablas separadas; cada cuenta de MySQL accede solo a lo que necesita.
- `password_hash` es un hash bcrypt. De la sesión se guarda el SHA-256 del token, no el token; caduca a las 24 horas.
- **Trazabilidad:** la cuenta de `clock-service` no puede modificar ni borrar fichajes, y la de `presence-service`
  tampoco las incidencias. Los borrados de asignaciones y excepciones quedan registrados en el data lake.

### Eventos

Todos llevan `eventId`, `occurredAt`, `source`, `type` y `personId` (quien realiza la acción), y nunca contraseñas,
tokens, DNI ni correos.

| Servicio | Eventos |
|---|---|
| `register` | `UserRegistered` |
| `login` | `LoggedIn`, `LoginFailed` (solo personas conocidas), `LoggedOut` |
| `organization` | `OrganizationCreated`, `MemberAdded`, `MemberRoleChanged`, `MemberRemoved` |
| `schedule` | `ScheduleDefined`, `ScheduleAssigned`, `AssignmentRemoved`, `ExceptionAdded`, `ExceptionRemoved` |
| `clock` | `ClockCodeGenerated`, `ClockRecorded`, `ClockRejected` |
| `presence` | `IncidentRegistered` |
| `employee` | `EmployeeSaved` |

Los marts no son la fuente de verdad: se derivan del data lake, y `processed_events` evita contar dos veces un evento.

## Ideas propias

### 1. Informes mensuales exportables

**Qué es.** En **Resumen**, quien administra o es responsable ve los totales del mes de todo el equipo y los descarga con
**Exportar a CSV**.

**Por qué mejora el trabajo.** El control de presencia acaba normalmente en una hoja de cálculo (nóminas, inspección).
Así los datos salen del sistema sin copiarlos a mano.

**Cómo está hecho.** `analytics-service` proyecta el data lake a tres marts (asistencia por persona y día, actividad por
tipo y día, incidencias por persona y mes), cada evento una sola vez. El frontend genera el CSV con `;` y marca UTF-8,
para que Excel en español lo abra con columnas y acentos correctos.

### 2. Fichaje con código temporal y QR

**Qué es.** Quien administra enseña un código de seis dígitos, también como QR, que se renueva cada 60 segundos. La
persona lo teclea o lo lee con la cámara, desde la web o desde la aplicación de escritorio.

**Por qué mejora el trabajo.** Obliga a estar donde se enseña el código, sin pedir la ubicación ni instalar nada en el
móvil.

**Cómo está hecho.** Solo administradores y responsables pueden generarlo. El enunciado pide tres frontends, que
cubre la web; la aplicación de escritorio es un añadido: un segundo cliente que usa el mismo contrato HTTP sin cambiar
el backend. La web dibuja el QR con código propio (`qrCode.js`, sin bibliotecas) y la aplicación lo genera y lo lee
con ZXing; no se usa ninguna API externa. La web no accede a la cámara: abre la
aplicación de escritorio (`clockin-qr://`), que lee el QR de la pantalla o de la cámara y entrega el código por
`127.0.0.1:47613`, respondiendo solo al origen de la web. El fichaje guarda si fue por código o por QR.

### 3. Lanzador de un solo clic

**Qué es.** `start.cmd` arranca el sistema completo, con datos de demostración, sin escribir comandos; `stop.cmd` lo
detiene conservando los datos.

**Por qué mejora el trabajo.** Son doce contenedores, un fichero de contraseñas y una aplicación de escritorio. El
lanzador convierte la ejecución desde una copia limpia en un único gesto, y muestra un mensaje claro si algo falla.

## Tests

No hay `pom.xml` raíz: cada módulo es independiente y se compila y prueba por separado (JDK 27 y Maven).

```bash
mvn -f register-service/pom.xml test
mvn -f login-service/pom.xml test
mvn -f organization-service/pom.xml test
mvn -f schedule-service/pom.xml test
mvn -f clock-service/pom.xml test
mvn -f presence-service/pom.xml test
mvn -f employee-service/pom.xml test
mvn -f analytics-service/pom.xml test
mvn -f clock-app/pom.xml test
node --test "frontend/test/*.test.js"
```

Los tests de los servicios también se ejecutan al construir sus imágenes de Docker: si alguno falla, no hay imagen.

## Verificación realizada

### Pruebas automatizadas

Resultado: **435 pruebas, todas en verde** (43 en `register-service`, 46 en `login-service`, 96 en
`organization-service`, 162 en `schedule-service`, 30 en `clock-service`, 35 en `presence-service`, 8 en
`employee-service`, 9 en `analytics-service`, 2 en la aplicación de escritorio y 4 en el frontend). Cubren las reglas
de cada tipo de horario, los casos de uso con dobles en memoria y reloj fijo, el cálculo de presencia, la numeración de
empleados, las rutas, los eventos y los resúmenes. Los almacenes MySQL y las pantallas (web y de escritorio) no tienen
pruebas automáticas.

### Comprobaciones manuales

| Comprobación | Cómo se hizo | Resultado |
|---|---|---|
| Sistema completo desde un volumen vacío | Proyecto de Compose aparte, llamadas a todos los servicios a través de nginx | MySQL crea tablas y cuentas y todos responden |
| Clon limpio | Clonar el repositorio en otra carpeta, arrancar con `start.cmd` y otro nombre de proyecto de Compose | Funciona |
| Registro y sesión | Entrar con DNI y con correo, y cerrar sesión | `200`; con datos malos `400`/`401`; el token cerrado deja de valer |
| La identidad no se falsifica | Petición con una cabecera `X-Person-Id` inventada | `401` |
| Rutas internas | Pedir `/internal/...` a través de nginx | `404` |
| Permisos | Acciones de administrador hechas por un empleado | `403` |
| Horarios | Crear los cuatro tipos, asignar en lote, solapar y marcar un festivo | Aviso de solape; el festivo no tiene tramos |
| Fichaje | Entrada y salida por la web y por la aplicación de escritorio; QR generado y leído | Fichaje registrado y visible en la consulta |
| Consulta | Jornada, equipo e incidencias como administrador y como empleado | Cada uno ve lo que le corresponde |
| Persistencia al reiniciar | Fichar, `docker compose down`, `docker compose up -d` y volver a consultar | Fichajes, horarios, asignaciones e incidencias iguales que antes |
| Fichaje incoherente | Salida sin entrada previa y entrada repetida | `409` en los dos casos |
| Persona inexistente | Añadir un DNI sin registrar; ficha e incidencia de un identificador que no existe | `404` |
| Horario no asignado | Asignar un horario que no existe; pedir los tramos de un día sin asignación | `404`; lista vacía |
| Fecha fuera de periodo y datos incompletos | Informe de más de 31 días; horario sin tipo | `400` |

## Límites conocidos

**Reglas de cómputo**
- Una salida olvidada solo se señala (`MISSING_EXIT`); no hay fichajes de corrección y las horas de ese día quedan mal.
- En horario partido, el estado sigue `PRESENT` aunque no se vuelva al segundo tramo.
- No hay rotación automática de turnos ni grupos: se asigna persona a persona, en lote.
- Las personas y sus fichas se dan de alta una a una; no hay importación desde CSV.
- Un turno o guardia de noche pertenece entero al día en que empieza. Una entrada cuenta para el tramo en cuyo horario
  cae, o que empieza en la hora siguiente, aunque sea al otro lado de medianoche; fuera de eso cuenta en su fecha.

**Fichaje**
- El informe diario de un identificador que no es miembro responde `200` sin horario si lo pide un administrador o
  responsable, en lugar de `404`.
- El código es compartido por la organización y puede usarlo cualquiera que lo reciba durante sus 60 segundos.
- El origen (`CODE`/`QR`) lo declara el cliente. No hay verificación de ubicación.
- La cámara virtual captura la pantalla mientras el lector está abierto. La biblioteca `webcam-capture` es antigua y la
  lectura con cámara física no está verificada.

**Concurrencia y persistencia**
- El solape de asignaciones se comprueba leyendo y después insertando, y la doble entrada o salida se impide dentro del
  proceso de `clock-service`: las dos cosas solo son seguras con una instancia.
- Guardar y publicar el evento son dos escrituras sin transacción; si falla el data lake, el evento se pierde.
- Crear una organización y su primer administrador son dos escrituras separadas.
- Cada servicio mantiene una única conexión a MySQL: si MySQL se reinicia, hay que reiniciar los servicios.
- `analytics-service` relee el data lake completo en cada consulta. No hay paginación.

**Comunicación**
- Si `organization-service` cae, los servicios que necesitan el rol no pueden responder; si cae `clock` o `schedule`,
  tampoco `presence`.
- Cualquier contenedor de la red puede llamar a las rutas `/internal`.

**Seguridad y privacidad**
- Solo HTTP, porque todo corre en local. No hay límite de intentos de inicio de sesión.
- El correo no se verifica.
- Solo se admite DNI, no NIE; y se comprueba la letra de control, no que el documento exista ni que sea de quien se
  registra.
- El token se guarda en `sessionStorage` del navegador.
- Un responsable ve la presencia de todos los miembros. En un uso real habría que informar a la plantilla y limitar
  quién ve cada dato (RGPD).
- Las contraseñas de `.env.example` son de ejemplo y deben cambiarse en cualquier uso real.

**Trazabilidad**
- Los fichajes y las incidencias solo se añaden. En cambio, borrar una asignación o una excepción, quitar un miembro
  o editar una ficha cambia la base de datos sin conservar la versión anterior.
- El rastro de esos cambios queda solo en los eventos del data lake, que indican quién actuó y cuándo, pero no guardan
  los valores anteriores, y no hay pantalla para consultarlos.

**Funcionalidad**
- La pantalla de horarios solo puede deshacer las excepciones añadidas en esa visita (no hay ruta para listarlas).
- El lanzador, la aplicación de escritorio desde la web y los scripts `.cmd` solo existen para Windows.
- Las pantallas de la web y de la aplicación de escritorio no tienen tests automáticos.

## Capturas del proyecto

### Acceso

#### Inicio de sesión

<img width="1351" height="683" alt="image" src="https://github.com/user-attachments/assets/8412e4bf-01c2-406f-a18e-317fbf4c7b24" />

#### Registro

<img width="1364" height="667" alt="image" src="https://github.com/user-attachments/assets/576df2b9-ad5e-4bdc-80d9-7a48e4e790e5" />

#### Elegir o crear una organización

<img width="1357" height="682" alt="image" src="https://github.com/user-attachments/assets/ae595c82-02f4-4ef9-b529-38ab9aee3322" />

#### Menú del administrador

<img width="1350" height="674" alt="image" src="https://github.com/user-attachments/assets/fd5daea2-ce58-4208-b86f-1c0f0b66f070" />

#### Menú del empleado

<img width="1357" height="518" alt="image" src="https://github.com/user-attachments/assets/4e7f18b1-9442-4052-8dfc-4d73ad2c0260" />

### Registro de asistencia

#### Fichar en la web

<img width="1349" height="668" alt="image" src="https://github.com/user-attachments/assets/07b119a3-dbfc-4944-8db7-3989bf561770" />

#### Leer el QR desde la web

<img width="1311" height="612" alt="image" src="https://github.com/user-attachments/assets/57ca286b-9178-472d-a464-242b47467bad" />

#### Aplicación de escritorio

<img width="1342" height="721" alt="image" src="https://github.com/user-attachments/assets/adbb8feb-8a23-46d1-8fd9-9312709c2239" />

#### Código de fichaje y QR

<img width="1353" height="627" alt="image" src="https://github.com/user-attachments/assets/2cce283f-8407-4650-a878-13535e98b6ba" />

### Consulta de presencia e incidencias

#### Mi jornada

<img width="1349" height="675" alt="image" src="https://github.com/user-attachments/assets/eff806f9-050b-4dd8-8a61-18a5bb144fec" />

#### Mi horario

<img width="1349" height="621" alt="image" src="https://github.com/user-attachments/assets/73acdfc4-171d-484d-b443-9a9d1bd0103b" />

#### Mi ficha

<img width="1350" height="628" alt="image" src="https://github.com/user-attachments/assets/869f788c-3c80-408c-8de8-25903d786c55" />

#### Mi equipo

<img width="1338" height="628" alt="image" src="https://github.com/user-attachments/assets/e54652d2-f0eb-4d6e-b639-f7ae2a29aef8" />

#### Resumen mensual y exportación a CSV

<img width="1342" height="629" alt="image" src="https://github.com/user-attachments/assets/a9d21457-5379-4251-ba03-d33056f4aeb1" />

### Definición de horarios y administración

#### Horarios creados

<img width="1340" height="485" alt="image" src="https://github.com/user-attachments/assets/a426c752-ce97-4a8a-911c-0cc436adaa4f" />

#### Nuevo horario

<img width="1346" height="629" alt="image" src="https://github.com/user-attachments/assets/c4e2ca17-549c-4ba8-a72e-1cc25a3a47d1" />

#### Personas

<img width="1343" height="634" alt="image" src="https://github.com/user-attachments/assets/0a169023-a28f-4bc6-a300-2feaee78b81d" />

#### Editar la ficha de un empleado

<img width="643" height="229" alt="image" src="https://github.com/user-attachments/assets/5893d995-67bf-489c-b54d-2bfceccff178" />

## Dependencias y versión de JDK

### Versión de JDK

- JDK 27

### Dependencias

- **Servicios**: Javalin 7.2.4, Gson 2.15.0, Logback 1.5.18, MySQL Connector/J 26.10.0 y bcrypt 0.10.2 (`register` y
  `login`); JUnit Jupiter 6.1.3 y AssertJ 3.27.7 (tests).
- **Aplicación de escritorio**: Gson 2.15.0, ZXing 3.5.3 (generar y leer QR) y webcam-capture 0.3.12 (cámara).
- **Frontend web**: ninguna. JavaScript nativo.
- **Docker**: `maven:3-eclipse-temurin-27` (compilación), `eclipse-temurin:27-jre` (ejecución), `nginx:stable`,
  `mysql:8.4`, `adminer` y `curlimages/curl` (datos de demostración).

## Estructura de la entrega

```
control-presencia/
├── start.cmd                   Lanzador de Windows (arranca todo y abre el navegador)
├── stop.cmd                    Detiene el sistema conservando los datos
├── clock-in.cmd                Compila y abre la aplicación de escritorio
├── enable-clock-button.cmd     Permite que la web abra la aplicación de escritorio
├── docker-compose.yaml         Define los contenedores y los volúmenes
├── .env.example                Variables de ejemplo (el .env real no se versiona)
├── mysql/init/                 Un fichero de tablas por servicio (01 a 07) y cuentas con permisos mínimos (08-users.sh)
├── nginx/                      Configuración de la pasarela
├── seed/                       Datos de demostración
├── frontend/                   Aplicación web (index.html, css/, js/)
├── clock-app/                  Aplicación de escritorio (Swing)
├── register-service/           Alta de personas
├── login-service/              Inicio y cierre de sesión
├── organization-service/       Organizaciones, miembros y roles
├── schedule-service/           Horarios, asignaciones y excepciones
├── clock-service/              Códigos de fichaje y fichajes
├── presence-service/           Cumplimiento del horario e incidencias
├── employee-service/           Fichas de empleado
├── analytics-service/          Resúmenes a partir del data lake
└── docs/                       Enunciado, decisiones y estado del proyecto
```

Los ocho servicios comparten la misma disposición interna:

```
<servicio>/
├── pom.xml
├── Dockerfile
└── src/
    ├── main/java/software/ulpgc/presencia/
    │   ├── Main.java           Arranque: conecta las piezas y publica las rutas
    │   ├── application/        Dominio y casos de uso (sin frameworks)
    │   └── infrastructure/     Adaptadores: HTTP, MySQL, ficheros, reloj...
    └── test/java/              Tests
```

### Módulos y clases principales

| Módulo | Responsabilidad | Clases principales |
|---|---|---|
| `register-service` | Alta de personas | `RegisterUserUseCase`, `User`; `MySqlUserStore`, `BCryptPasswordHasher` |
| `login-service` | Sesiones | `LoginUseCase`, `LogoutUseCase`, `VerifySessionUseCase`, `Session`; `MySqlSessionStore`, `SecureRandomTokenGenerator` |
| `organization-service` | Organizaciones y roles | `Organization`, `Membership`, `Role`, `MembershipRules`; `CreateOrganizationUseCase`, `AddMemberUseCase`, `ChangeMemberRoleUseCase`, `RemoveMemberUseCase` |
| `schedule-service` | Horarios | `Schedule`, `TimeSlot`, `Assignment`, `ScheduleException`; `ContinuousRule`, `SplitRule`, `ShiftRule`, `OnCallRule`, `ExpectedSlotsRules`; `DefineScheduleUseCase`, `AssignScheduleUseCase` |
| `clock-service` | Fichajes | `Punch`, `ClockCode`, `ClockRules`; `GenerateClockCodeUseCase`, `RecordClockUseCase`, `ListPunchesUseCase` |
| `presence-service` | Cumplimiento | `PresenceRules`, `Punctuality`, `DayReport`, `Incident`; `DailyReportUseCase`, `PeriodReportUseCase`, `RegisterIncidentUseCase` |
| `employee-service` | Fichas | `Employee`, `EmployeeAccessRules`; `SaveEmployeeUseCase`, `GetEmployeeUseCase`, `ListEmployeesUseCase` |
| `analytics-service` | Resúmenes | `MartProjector`, `MartProjection`, `GetAnalyticsUseCase`; `FileEventLog`, `MySqlAnalyticsStore` |
| `clock-app` | Fichaje de escritorio | `ClockPanel`, `CodePanel`, `ScanDialog`; `HttpPresenceApi`, `ZxingQrImages`, `ScreenCamera`, `WebcamCamera`, `CodeRelay` |
| `frontend` | Interfaz web | `ui/views/`, `application/`, `adapters/http/` |

### Dónde está cada cosa

- **Reglas de cada tipo de horario**: `schedule-service/.../application/domain/rules/`
- **Cálculo de presencia**: `presence-service/.../application/domain/rules/`
- **Modelo del dominio**: `<servicio>/.../application/model/`
- **Casos de uso**: `<servicio>/.../application/usecase/`
- **Puertos**: `<servicio>/.../application/ports/`
- **Adaptadores**: `<servicio>/.../infrastructure/adapters/`
- **Tests**: `<servicio>/src/test/java/`
- **Código del frontend**: `frontend/js/`
