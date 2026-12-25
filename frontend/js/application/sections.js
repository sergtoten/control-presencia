const EVERYONE = ["EMPLOYEE", "MANAGER", "ADMIN"];
const SUPERVISORS = ["MANAGER", "ADMIN"];
const ADMINS = ["ADMIN"];

export const SECTIONS = [
    {id: "punch", title: "Fichar", description: "Registrar mi entrada o mi salida", icon: "clock", roles: EVERYONE},
    {id: "my-day", title: "Mi jornada", description: "Mis fichajes, horas y retrasos", icon: "clock", roles: EVERYONE},
    {id: "my-schedule", title: "Mi horario", description: "Qué días y a qué horas trabajo", icon: "calendar", roles: EVERYONE},
    {id: "my-profile", title: "Mi ficha", description: "Mis datos de empleado", icon: "person", roles: EVERYONE},
    {id: "team", title: "Mi equipo", description: "Presencia e incidencias de todos", icon: "team", roles: SUPERVISORS},
    {id: "summary", title: "Resumen", description: "Totales del mes de todo el equipo", icon: "schedule", roles: SUPERVISORS},
    {id: "clock-code", title: "Código de fichaje", description: "Generar el código para fichar", icon: "code", roles: SUPERVISORS},
    {id: "schedules", title: "Horarios", description: "Crear, asignar y marcar festivos", icon: "schedule", roles: ADMINS},
    {id: "members", title: "Personas", description: "Añadir gente y editar sus fichas", icon: "add", roles: ADMINS}
];

export const sectionsFor = role => SECTIONS.filter(section => section.roles.includes(role));

export const ROLE_NAMES = {ADMIN: "Administrador", MANAGER: "Responsable", EMPLOYEE: "Empleado"};
