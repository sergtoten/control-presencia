// Fechas "AAAA-MM-DD". La zona es la misma que usa el servidor.
export const ZONE = "Atlantic/Canary";

export const today = (now = new Date()) => new Intl.DateTimeFormat("en-CA", {timeZone: ZONE}).format(now);

export function addDays(iso, amount) {
    const day = new Date(`${iso}T00:00:00Z`);
    day.setUTCDate(day.getUTCDate() + amount);
    return day.toISOString().slice(0, 10);
}

export const mondayOf = iso => addDays(iso, -((new Date(`${iso}T00:00:00Z`).getUTCDay() + 6) % 7));

export const weekOf = iso => Array.from({length: 7}, (_, index) => addDays(mondayOf(iso), index));

// Del día 1 al último del mes, sin pasar de hoy; null si el mes aún no ha empezado.
export function monthRange(month, limit) {
    const [year, number] = month.split("-").map(Number);
    const from = `${month}-01`;
    const last = new Date(Date.UTC(year, number, 0)).toISOString().slice(0, 10);
    return from > limit ? null : {from, to: last < limit ? last : limit};
}

export const longDay = iso => new Intl.DateTimeFormat("es-ES",
    {weekday: "long", day: "numeric", month: "long", timeZone: "UTC"}).format(new Date(`${iso}T00:00:00Z`));

export const timeOf = instant => new Intl.DateTimeFormat("es-ES",
    {hour: "2-digit", minute: "2-digit", timeZone: ZONE}).format(new Date(instant));

export const hours = minutes => `${Math.floor(minutes / 60)} h ${String(minutes % 60).padStart(2, "0")} min`;
