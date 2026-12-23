# control-presencia

Proyecto extraordinario de Ingeniería de Software 2 (ULPGC): sistema de control de presencia
(fichajes, horarios corrido/partido/turnos/guardias, consulta e incidencias), en Java con
arquitectura hexagonal. Entrega: **fecha por confirmar**. Proyecto individual, repositorio público
`control-presencia`.

## Estructura
- Backend independiente + al menos tres frontends/módulos: fichaje, consulta y administración de horarios.
- La estructura exacta (un backend o varios servicios, persistencia, tecnología de frontend) **está por decidir**:
  ver "Decisiones abiertas" en `docs/03-reglas-y-decisiones.md`. No fijarla sin preguntarme.
- En chess-software no había `pom.xml` raíz por indicación del profesor; aquí no se asume nada hasta confirmarlo.

## Compilar y probar (Windows, Git Bash)
Pendiente de confirmar JDK y rutas. En chess-software: JDK 27 en `~/.jdks/openjdk-27.0.1.0.3` y Maven del plugin de IntelliJ
(`mvn` no está en el PATH):
```bash
export JAVA_HOME="$HOME/.jdks/openjdk-27.0.1.0.3"
MVN="$LOCALAPPDATA/Programs/IntelliJ IDEA/plugins/maven-plugin/lib/maven3/bin/mvn"
"$MVN" -B -f <modulo>/pom.xml test
```
Actualizar esta sección cuando exista el primer `pom.xml`.

## Memoria del proyecto
@docs/01-estado.md
@docs/02-enunciado.md
@docs/03-reglas-y-decisiones.md
@docs/04-proyecto.md
@docs/05-reutilizable-chess.md

## Reglas de trabajo
- **Solo marcar algo como "hecho" si yo lo confirmo explícitamente.** Lo que veas en el
  código va en `docs/01-estado.md` como "detectado, pendiente de confirmación".
- Revisar mi código contra el enunciado (`docs/02-enunciado.md`) y **avisarme** de los
  errores; no corregirlos sin preguntar.
- Prefiero escribir el código yo y que se me revise. Si digo "no necesito código", dar solo guía.
- **Validar solo donde aporta seguridad**: casos de uso, servicios y adaptadores de entrada
  (HTTP, deserializar datos de fuera). Ahí rechazar persona inexistente, fichaje duplicado o
  incoherente, salida sin entrada, horario no asignado, fecha fuera de periodo y datos incompletos.
  No en el modelo ni en código interno: nada de null-checks repetidos ni try/catch "por si acaso".
  Si dudo de que un caso lo merezca, preguntar antes de añadirlo.
- **Tests:** puedes escribirlos, pero antes propón la lista de casos para que descarte los que no vea necesarios.
- **Preguntarme antes de hacer cambios grandes** (varios archivos, mover paquetes, cambiar contratos o puertos).
- No hacer commits ni push salvo que lo pida.
- "respro" = regenerar los cuatro .md de `docs/`.

## Arquitectura hexagonal
- Las dependencias apuntan hacia dentro. El modelo no importa servicios de dominio, puertos ni infraestructura.
- Servicios de dominio dependen solo del modelo. Puertos en `application.ports`; adaptadores (HTTP, persistencia) en `infrastructure.adapters`.
- Los casos de uso no dependen de ningún framework HTTP. **Sin dependencias circulares.**
- **Las reglas de cada tipo de horario (corrido, partido, turno, guardia) son explícitas** (una clase o estrategia por tipo), no `if` dispersos: lo pide el enunciado.
- La hora actual entra por un puerto `Clock` para poder probar retrasos y salidas tempranas.
- Los fichajes son un registro **trazable y auditable**: solo se añaden; una corrección es un evento nuevo.

## Privacidad del repositorio
`docs/` y `CLAUDE.md` **sí se suben** al repositorio (lo pide el profesor). Como el repo es público, revisar que no lleven nada sensible.
Sin datos personales reales (personas de prueba ficticias), credenciales ni rutas absolutas en el repo.

## Al terminar una tarea
1. Actualizar `docs/01-estado.md` (sección "Detectado…" y "Pendiente").
2. Proponerme qué elementos pasar a "Hecho"; no moverlos hasta que lo confirme.
