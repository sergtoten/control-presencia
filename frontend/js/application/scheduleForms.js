// Traduce lo que se elige en pantalla a lo que espera el servidor.
export const WEEK = [
    ["MONDAY", "Lun"], ["TUESDAY", "Mar"], ["WEDNESDAY", "Mié"], ["THURSDAY", "Jue"],
    ["FRIDAY", "Vie"], ["SATURDAY", "Sáb"], ["SUNDAY", "Dom"]
];

export const TYPES = {
    CONTINUOUS: {label: "Jornada continua", example: "Oficina: de 08:00 a 15:00", weekly: true},
    SPLIT: {label: "Jornada partida", example: "Restaurante: mañana y tarde", weekly: true},
    SHIFTS: {label: "Turnos", example: "Hospital: mañana, tarde, noche", weekly: false},
    ON_CALL: {label: "Guardia de 24 h", example: "Un día entero de servicio", weekly: false}
};

export const MAX_ASSIGNMENTS = 500;

export class FormError extends Error {}

export function slotsFor(type, rows) {
    if (type === "ON_CALL") return [{start: rows[0].start, end: rows[0].start}];
    return rows.map(({name, start, end}) => type === "SHIFTS" ? {name: name.trim(), start, end} : {start, end});
}

// Fechas "AAAA-MM-DD" en UTC para que el cambio de hora no salte ni repita días.
export function datesBetween(from, to, weekdays) {
    const dates = [];
    for (let day = new Date(`${from}T00:00:00Z`); day <= new Date(`${to}T00:00:00Z`); day.setUTCDate(day.getUTCDate() + 1)) {
        if (weekdays.includes(WEEK[(day.getUTCDay() + 6) % 7][0])) dates.push(day.toISOString().slice(0, 10));
        if (dates.length > MAX_ASSIGNMENTS) break;
    }
    return dates;
}

export function assignmentsFor(type, {people, from, to, weekdays, shift}) {
    if (people.length === 0) throw new FormError("Elige al menos una persona.");
    if (from > to) throw new FormError("La fecha final no puede ser anterior a la inicial.");
    if (TYPES[type].weekly) return people.map(personId => ({personId, from, to}));

    const dates = datesBetween(from, to, weekdays);
    if (dates.length === 0) throw new FormError("Con esos días de la semana no queda ninguna fecha.");
    if (dates.length * people.length > MAX_ASSIGNMENTS) throw new FormError("Son demasiados días de una vez. Asigna un periodo más corto.");
    return people.flatMap(personId => dates.map(date =>
        type === "SHIFTS" ? {personId, date, shift} : {personId, date}));
}

export const formatDate = iso => iso.split("-").reverse().join("/");

export function describe(schedule) {
    const hours = schedule.slots
        .map(slot => `${slot.name ? `${slot.name} ` : ""}${slot.start}–${slot.end}`)
        .join(" · ");
    const days = WEEK.filter(([key]) => schedule.days.includes(key)).map(([, label]) => label).join(", ");
    return days ? `${hours} (${days})` : hours;
}
