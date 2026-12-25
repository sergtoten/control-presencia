export const DAY_STATUS = {
    PRESENT: {text: "Presente", tone: "good"},
    PENDING_EXIT: {text: "Dentro, sin salida todavía", tone: "good"},
    MISSING_EXIT: {text: "Falta fichar la salida", tone: "bad"},
    ABSENT: {text: "Ausente", tone: "bad"},
    NOT_STARTED: {text: "Aún no ha empezado", tone: "quiet"},
    NOT_SCHEDULED: {text: "No le toca trabajar", tone: "quiet"}
};

export const INCIDENT_TYPES = {
    JUSTIFIED_ABSENCE: "Ausencia justificada",
    JUSTIFIED_DELAY: "Retraso justificado",
    MISSING_CLOCK_OUT: "Olvidó fichar la salida",
    OTHER: "Otra"
};
