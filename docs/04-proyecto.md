# 04 · Estructura del proyecto

Repositorio: `control-presencia` (Java, arquitectura hexagonal). Rama principal = versión final evaluable. **Nota (29 dic 2026):** el proyecto ya está implementado y la referencia es el `README.md`; este documento conserva el plan inicial, así que las secciones que siguen a la de microservicios son borradores de entonces.

## DECIDIDO: microservicios (12 dic 2026; sustituye al "backend único" de abajo)
Cada servicio es hexagonal por dentro y tiene su almacén/permisos propios. Orden de construcción:
| # | Servicio | Papel | Reutiliza de chess |
|---|---|---|---|
| 1 | `register-service` | Alta de persona: DNI, email, nombre, contraseña (hash); sin rol | `register-service` |
| 2 | `login-service` | Login con DNI + contraseña; sesión (sin rol); `/session` para el `auth_request` de nginx, que valida la pertenencia a `X-Org-Id` y devuelve el rol en esa organización; logout | `login-service` |
| 3 | `organization-service` | Organizaciones, membresías (rol por organización) e invitaciones (enlace; correo opcional) | nuevo |
| 4 | `schedule-service` | Horarios (regla explícita por tipo), tramos, excepciones, asignación persona/grupo + periodo | nuevo |
| 4b | `employee-service` | Ficha del empleado por organización: datos de la persona (solo lectura) + datos de empleo; permisos por rol en su dominio | nuevo |
| 5 | `clock-service` | Fichajes como log inmutable (persona, fecha-hora, tipo, origen); valida duplicado/salida sin entrada | `game-service` (data lake) |
| 6 | `presence-service` | Estado diario, retrasos, horas, desviación, incidencias; proyección perezosa e idempotente | `analytics-service` |
| 7 | observer/listener en cada servicio + data lake (todo) + `analytics-service` (marts MySQL) (**obligatorio, lo pidió el profesor**) | `PresenceEvent` sellado (sesión de asistencia, sala, documento, archivo...) → log JSONL de solo añadir | `GameEvent` + data lake |

Datos: una MySQL compartida con **usuarios de BD de permisos mínimos por servicio** (como `mysql/init/02-users.sh` de chess; aquí `08-users.sh`, con un fichero de tablas por servicio): `register` solo INSERT en `users`/`credentials`; `login` SELECT en ellas y SELECT/INSERT/DELETE en `sessions`. El rol vive en `memberships` (por organización), no en `users` ni en `sessions`. nginx delante con `auth_request` y cabecera `X-Person-Id` (+ rol). Frontends: fichaje→clock, administración→schedule/register, consulta→presence.

## Sistema (nivel 1: arquitectura de sistemas) — borrador anterior, a reescribir con los microservicios
| Pieza | Papel |
|---|---|
| ~~Backend (API HTTP + JSON)~~ | (superado) Ahora son los servicios de arriba; el paquete base `software.ulpgc.presence` sigue sin confirmar |
| Frontend de **fichaje** (todos los roles) | Entrada, salida y estado actual de una persona |
| Frontend de **consulta** (`EMPLOYEE` lo suyo; `MANAGER`/`ADMIN` todos) | Registros por persona, día o periodo; presencia actual; incidencias; resumen de horas |
| Frontend de **administración** (solo `ADMIN`) | Definir horarios (corrido, partido, turnos/guardias), asignarlos a personas o grupos por periodo y cambiar roles |

Login único; tras entrar se muestran los módulos según el rol (el backend es quien cumple el permiso). Login con selector DNI/Correo (ver `03`).
| Almacenamiento | Por decidir (log de fichajes solo-añadir + horarios/personas), ver `03` |

Los tres frontends hablan con el backend solo por el contrato HTTP, mediante un adaptador sustituible (doble de prueba). Ninguno escribe en la BD.

## Backend (nivel 2: hexagonal, propuesta)
Paquetes bajo `software.ulpgc.presence` (nombre a confirmar):
- `application.model`: `Person`, `Assignment`, `Schedule`, `TimeSlot`, `Shift`, `OnCall`, `ClockEvent`, `Incident`, `DayStatus`.
- `application.domain.service`: evaluación de presencia (una regla por tipo de horario: corrido, partido, turno, guardia), cálculo de horas trabajadas y desviación.
- `application.ports`: `ClockEventStore`, `ScheduleStore`, `PersonStore`, `Clock`, serializadores.
- `application.usecases`: `ClockInUseCase`, `ClockOutUseCase`, `CurrentStatusUseCase`, `ListClockEventsUseCase`, `DefineScheduleUseCase`, `AssignScheduleUseCase`, `DailySummaryUseCase`, `RegisterIncidentUseCase`.
- `infrastructure.adapters`: HTTP (Javalin u otro), persistencia, JSON.
- `Main`: composición; puerto, rutas de datos y base de datos por variables de entorno con valor por defecto.

## Tipos de horario (a implementar, reglas explícitas)
| Tipo | Ejemplo | Particularidad |
|---|---|---|
| Corrido | Oficina 08:00–15:00 | Un tramo diario |
| Partido | Restaurante 10:00–14:00 + 17:00–21:00 | Varios tramos por día; la pausa no cuenta |
| Turno | Hospital mañana / tarde / noche | Rotación; la noche cruza medianoche |
| Guardia | Hospital 24 h | Cobertura continua, fuera del calendario normal |
| Excepciones | Festivo, baja, cambio puntual | Sobrescriben el horario de un día |

## Tests
`src/test/java/...`: dominio (cada tipo de horario, retraso, salida temprana, medianoche, duplicado, salida sin entrada), casos de uso con dobles en memoria y reloj fijo, adaptador HTTP si compensa.

## Ejecución (objetivo)
- Backend independiente con `mvn` (y quizá Docker Compose). Datos iniciales: tres horarios de ejemplo y personas ficticias cargadas al arrancar. Configuración documentada en el README.

## Reglas del repo
- `.gitignore` para Java/IntelliJ; sin `target`, `out`, `build`, `bin`, `.class`, `.jar`, `.war`, `.zip`, `.exe`.
- Sin rutas absolutas, credenciales ni datos personales reales.
- Incluir `pom.xml`, `src`, `README.md`.
- `docs/` y `CLAUDE.md` **sí se versionan** (lo pide el profesor), sin datos sensibles.

## Referencias locales
- `AssistApp/myProject/assistProject` (módulos `employee-*`, `building-*`, `tracking-service`, `register-store`), `portero` y `register`: trabajos anteriores de la asignatura; posible referencia, no obligatoria.
- `AJEDREZ/.../chess-software`: proyecto hermano de donde se heredan reglas, estilo hexagonal y decisiones (ver `03`).
