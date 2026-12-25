import {el} from "../dom.js";
import {accessLayout} from "../layout.js";
import {submitting} from "../messages.js";

const IDENTIFIERS = {
    dni: {label: "DNI", type: "text", placeholder: "12345678Z", autocomplete: "username"},
    email: {label: "Correo", type: "email", placeholder: "nombre@ejemplo.com", autocomplete: "email"}
};

export function loginView({session, navigate, notice}) {
    const message = el("p", {class: notice ? "message ok" : "message", role: "alert"}, notice ?? "");
    const caption = el("span", {}, IDENTIFIERS.dni.label);
    const identifier = el("input", {name: "identifier", required: true, ...IDENTIFIERS.dni, label: null});

    const options = Object.entries(IDENTIFIERS).map(([key, option]) =>
        el("button", {type: "button", "aria-pressed": String(key === "dni"), onclick: event => {
            options.forEach(other => other.setAttribute("aria-pressed", String(other === event.currentTarget)));
            caption.textContent = option.label;
            identifier.type = option.type;
            identifier.placeholder = option.placeholder;
            identifier.autocomplete = option.autocomplete;
            identifier.value = "";
            identifier.focus();
        }}, option.label));

    const form = el("form", {onsubmit: event => {
            message.className = "message";
            submitting(event, message, async data => {
                await session.signIn(data.identifier, data.password);
                navigate("#/organizations");
            });
        }},
        el("div", {class: "switch", role: "group", "aria-label": "Entrar con"}, options),
        el("label", {}, caption, identifier),
        el("label", {}, "Contraseña",
            el("input", {name: "password", type: "password", required: true, autocomplete: "current-password"})),
        message,
        el("button", {type: "submit"}, "Entrar"));

    return accessLayout(
        el("h2", {}, "Iniciar sesión"),
        form,
        el("p", {class: "muted"}, "¿No tienes cuenta? ", el("a", {class: "link", href: "#/register"}, "Regístrate")));
}
