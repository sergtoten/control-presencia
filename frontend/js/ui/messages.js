import {FormError} from "../application/scheduleForms.js";

const FIELDS = {
    "dni": "Revisa el DNI: 8 números y su letra.",
    "name": "Revisa el nombre: solo letras.",
    "email": "Revisa el correo.",
    "password": "La contraseña debe tener al menos 8 caracteres.",
    "identifier": "Escribe tu DNI o tu correo.",
    "position": "Revisa el cargo.",
    "employee number": "Revisa el número de empleado.",
    "workplace": "Revisa el centro de trabajo.",
    "contract type": "Revisa el tipo de contrato.",
    "hire date": "Revisa la fecha de alta.",
    "slots": "Revisa las horas.",
    "date": "Revisa la fecha.",
    "assignments": "Revisa las personas y las fechas.",
    "description": "Escribe qué pasó (máximo 500 letras).",
    "to": "El periodo no es válido."
};

export function messageFor(error) {
    if (error instanceof FormError) return error.message;
    if (error.status === 0) return "No se puede conectar con el servidor.";
    if (error.status === 400) return FIELDS[error.message.replace("missing or malformed ", "")] ?? "Hay algún dato mal escrito.";
    if (error.status >= 500) return "Algo ha fallado en el servidor. Inténtalo de nuevo en un momento.";
    return {
        "invalid identifier or password": "El DNI o correo y la contraseña no coinciden.",
        "a user with this dni or email already exists": "Ya hay una cuenta con ese DNI o correo.",
        "an organization with this name already exists": "Ya hay una organización con ese nombre.",
        "person not found": "No hay nadie registrado con ese DNI.",
        "Already a member": "Esa persona ya está en la organización.",
        "Admin limit reached": "Solo puede haber dos administradores.",
        "Last admin": "Tiene que quedar al menos un administrador.",
        "Not an admin": "Solo un administrador puede hacer esto.",
        "Employee number already in use": "Ese número de empleado ya lo tiene otra persona.",
        "Invalid or expired code": "El código no vale o ha caducado.",
        "Already clocked in": "Ya habías fichado la entrada.",
        "Not clocked in": "Todavía no has fichado la entrada.",
        "Duplicate schedule name": "Ya hay un horario con ese nombre.",
        "Invalid slots": "Esas horas no valen para este tipo de horario.",
        "Assignment overlaps with an existing one": "Alguna persona ya tiene un horario en esas fechas.",
        "Shift not in schedule": "Ese turno no existe en el horario."
    }[error.message] ?? "No se ha podido completar la operación.";
}

// Envía un formulario mostrando el fallo debajo y sin permitir dobles envíos.
export async function submitting(event, message, action) {
    event.preventDefault();
    const button = event.target.querySelector("button[type=submit]");
    button.disabled = true;
    message.textContent = "";
    try {
        await action(Object.fromEntries(new FormData(event.target)));
    } catch (error) {
        message.textContent = messageFor(error);
    } finally {
        button.disabled = false;
    }
}
