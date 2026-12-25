import {el} from "../dom.js";
import {accessLayout} from "../layout.js";
import {submitting} from "../messages.js";

const field = (label, attributes) => el("label", {}, label, el("input", {required: true, ...attributes}));

export function registerView({session, navigate}) {
    const message = el("p", {class: "message", role: "alert"});
    const form = el("form", {onsubmit: event => submitting(event, message, async person => {
            await session.register(person);
            navigate("#/login", "Cuenta creada. Ya puedes entrar.");
        })},
        field("Nombre y apellidos", {name: "name", maxlength: 100, autocomplete: "name"}),
        field("DNI", {name: "dni", maxlength: 9, placeholder: "12345678Z"}),
        field("Correo", {name: "email", type: "email", autocomplete: "email"}),
        field("Contraseña (mínimo 8 caracteres)", {name: "password", type: "password", minlength: 8, autocomplete: "new-password"}),
        message,
        el("button", {type: "submit"}, "Crear cuenta"));

    return accessLayout(
        el("h2", {}, "Crear cuenta"),
        form,
        el("p", {class: "muted"}, "¿Ya tienes cuenta? ", el("a", {class: "link", href: "#/login"}, "Inicia sesión")));
}
