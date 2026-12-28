# Diagramas de control-presencia

Diagramas de arquitectura en ``: uno general del sistema, uno por servicio y uno de la aplicación de
escritorio. Se abren con draw.io Desktop, el plugin *Diagrams.net Integration* de IntelliJ o [app.diagrams.net](https://app.diagrams.net).

En cada servicio se ven las capas hexagonales: adaptadores de entrada, casos de uso, dominio, modelo, puertos y
adaptadores de salida. La flecha continua significa *usa o llama* y la discontinua con triángulo, *implementa*.

## General

### Arquitectura general
Web, aplicación de escritorio, nginx, los ocho servicios, MySQL y data lake, con las llamadas entre servicios.

![Diagrama de arquitectura general](control-presencia.drawio.svg)

[Fuente](diagrama-general.drawio)

## Servicios y aplicación de escritorio

### register-service
Alta de personas (DNI, email, nombre y contraseña con hash) sin rol.

![Diagrama de register-service](register-service/register-service.drawio.svg)

[Fuente](register-service/diagrama.drawio)

### login-service
Inicio y cierre de sesión con DNI o email, y comprobación de la sesión para nginx (`X-Person-Id`).

![Diagrama de login-service](login-service/login-service.drawio.svg)

[Fuente](login-service/diagrama.drawio)

### organization-service
Organizaciones y membresías con rol (`ADMIN`, `MANAGER`, `EMPLOYEE`).

![Diagrama de organization-service](organization-service/organization-service.drawio.svg)

[Fuente](organization-service/diagrama.drawio)

### schedule-service
Horarios con una regla por tipo (corrido, partido, turnos y guardia), asignaciones y excepciones.

![Diagrama de schedule-service](schedule-service/schedule-service.drawio.svg)

[Fuente](schedule-service/diagrama.drawio)

### clock-service
Códigos de fichaje y fichajes de entrada y salida.

![Diagrama de clock-service](clock-service/clock-service.drawio.svg)

[Fuente](clock-service/diagrama.drawio)

### presence-service
Estado del día, retrasos, horas trabajadas e incidencias.

![Diagrama de presence-service](presence-service/presence-service.drawio.svg)

[Fuente](presence-service/diagrama.drawio)

### employee-service
Ficha del empleado en cada organización, con número automático u opcionalmente propio.

![Diagrama de employee-service](employee-service/employee-service.drawio.svg)

[Fuente](employee-service/diagrama.drawio)

### analytics-service
Marts en MySQL a partir del data lake.

![Diagrama de analytics-service](analytics-service/analytics-service.drawio.svg)

[Fuente](analytics-service/diagrama.drawio)

### clock-app
Aplicación Swing: fichaje, pantalla de QR y lector con cámara.

![Diagrama de clock-app](clock-app/clock-app.drawio.svg)

[Fuente](clock-app/diagrama.drawio)
