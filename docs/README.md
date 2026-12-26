# Diagramas de control-presencia

Diagramas UML en `docs/diagrams/`, generados a partir del código. Se abren con draw.io Desktop, el plugin *Diagrams.net Integration* de IntelliJ o [app.diagrams.net](https://app.diagrams.net).

En los diagramas de clases, el triángulo significa *implementa* o *hereda* y el subrayado *estático*. Las dependencias de cada clase son sus atributos: no se dibujan como flechas para que las líneas no se crucen. Tampoco salen los lectores de entrada, las vistas ni los DTO.

## General

### Arquitectura general
Web, aplicación de escritorio, nginx, los ocho servicios, MySQL y data lake, con las llamadas entre servicios.

![Diagrama de arquitectura general](diagrams/control-presencia.drawio.svg)

[Fuente](diagrams/diagrama-general.drawio)

## Servicios y aplicación de escritorio

### register-service
Alta de personas (DNI, email, nombre y contraseña con hash) sin rol.

![Diagrama de register-service](diagrams/register-service/register-service.drawio.svg)

[Fuente](diagrams/register-service/diagrama.drawio)

### login-service
Inicio y cierre de sesión con DNI o email, y comprobación de la sesión para nginx (`X-Person-Id`).

![Diagrama de login-service](diagrams/login-service/login-service.svg)

[Fuente](diagrams/login-service/diagrama.drawio)

### organization-service
Organizaciones y membresías con rol (`ADMIN`, `MANAGER`, `EMPLOYEE`).

![Diagrama de organization-service](diagrams/organization-service/organization-service.drawio.svg)

[Fuente](diagrams/organization-service/diagrama.drawio)

### schedule-service
Horarios con una regla por tipo (corrido, partido, turnos y guardia), asignaciones y excepciones.

![Diagrama de schedule-service](diagrams/schedule-service/schedule-service.drawio.svg)

[Fuente](diagrams/schedule-service/diagrama.drawio)

### clock-service
Códigos de fichaje y fichajes de entrada y salida.

![Diagrama de clock-service](diagrams/clock-service/clock-service.drawio.svg)

[Fuente](diagrams/clock-service/diagrama.drawio)

### presence-service
Estado del día, retrasos, horas trabajadas e incidencias.

![Diagrama de presence-service](diagrams/presence-service/presence-service.drawio.svg)

[Fuente](diagrams/presence-service/diagrama.drawio)

### employee-service
Ficha del empleado en cada organización, con número automático u opcionalmente propio.

![Diagrama de employee-service](diagrams/employee-service/employee-service.drawio.svg)

[Fuente](diagrams/employee-service/diagrama.drawio)

### analytics-service
Marts en MySQL a partir del data lake.

![Diagrama de analytics-service](diagrams/analytics-service/analytics-service.drawio.svg)

[Fuente](diagrams/analytics-service/diagrama.drawio)

### clock-app
Aplicación Swing: fichaje, pantalla de QR y lector con cámara.

![Diagrama de clock-app](diagrams/clock-app/clock-app.svg)

[Fuente](diagrams/clock-app/diagrama.drawio)
