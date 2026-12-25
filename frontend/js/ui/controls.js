import {el} from "./dom.js";
import {messageFor} from "./messages.js";

export const field = (label, attributes) => el("label", {}, label, el("input", {required: true, ...attributes}));

export const select = (label, attributes, options) => el("label", {}, label,
    el("select", attributes, options.map(([value, text, selected]) => el("option", {value, selected}, text))));

export const check = (label, attributes) => el("label", {class: "check"}, el("input", {type: "checkbox", ...attributes}), label);

// Botón que pide un segundo clic antes de borrar.
export function confirmButton(label, action) {
    let armed = false;
    const button = el("button", {type: "button", class: "danger", onclick: async () => {
        if (!armed) {
            armed = true;
            button.textContent = "Pulsa otra vez para confirmar";
            setTimeout(() => {
                armed = false;
                button.textContent = label;
            }, 4000);
            return;
        }
        button.disabled = true;
        await action();
        button.disabled = false;
    }}, label);
    return button;
}

// Ejecuta una acción dejando el resultado escrito en "message"; si la sesión caducó, vuelve al login.
export async function run(message, onExpired, action, success = "") {
    message.className = "message";
    message.textContent = "";
    try {
        await action();
        message.className = "message ok";
        message.textContent = success;
    } catch (error) {
        if (error.status === 401) return onExpired();
        message.textContent = messageFor(error);
    }
}

export function formRunner(message, onExpired, action, success) {
    return async event => {
        event.preventDefault();
        const button = event.target.querySelector("button[type=submit]");
        button.disabled = true;
        await run(message, onExpired, () => action(event.target), success);
        button.disabled = false;
    };
}
