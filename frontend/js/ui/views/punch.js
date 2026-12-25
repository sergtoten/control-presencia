import {el} from "../dom.js";
import {pageLayout} from "../layout.js";
import {field, run} from "../controls.js";
import {timeOf} from "../../application/calendar.js";

export function punchView({organization, personId, punching, qrReader, onSignOut, onExpired}) {
    const id = organization.organizationId;
    const status = el("p", {class: "status"}, "Cargando…");
    const message = el("p", {class: "message", role: "alert"});
    const code = field("Código de 6 números", {name: "code", inputmode: "numeric", maxlength: 7, autocomplete: "off"});
    const input = code.querySelector("input");
    const enter = el("button", {type: "button", disabled: true}, "Fichar entrada");
    const leave = el("button", {type: "button", disabled: true}, "Fichar salida");
    const scan = el("button", {type: "button", class: "secondary", disabled: true}, "Leer QR");
    let present = false;

    const show = current => {
        present = current.present;
        status.textContent = present ? `Estás dentro desde las ${timeOf(current.since)}` : "Ahora mismo estás fuera";
        enter.disabled = present;
        leave.disabled = !present;
        scan.disabled = false;
    };

    const refresh = () => run(message, onExpired, async () => show(await punching.status(id, personId)));

    const punch = (type, origin, value) => run(message, onExpired, async () => {
        await punching.punch(id, {type, origin, code: value});
        input.value = "";
        show(await punching.status(id, personId));
    }, type === "IN" ? "Entrada fichada." : "Salida fichada.");

    const notice = text => {
        message.className = "message";
        message.textContent = text;
    };

    const typed = type => {
        const value = input.value.replaceAll(" ", "");
        notice("");
        if (!/^[0-9]{6}$/.test(value)) return notice("El código son 6 números.");
        punch(type, "CODE", value);
    };

    enter.addEventListener("click", () => typed("IN"));
    leave.addEventListener("click", () => typed("OUT"));
    scan.addEventListener("click", async () => {
        notice("Abriendo el lector… Si el navegador pregunta, acepta.");
        scan.disabled = true;
        const value = await qrReader.read();
        scan.disabled = false;
        if (!value) return notice("No se ha leído ningún QR. Si no se abre el lector, ejecuta start.cmd.");
        notice("");
        punch(present ? "OUT" : "IN", "QR", value);
    });

    refresh();

    return pageLayout({organization, onSignOut},
        el("div", {}, el("h1", {}, "Fichar"), el("p", {class: "muted"}, "Escribe el código que te enseñen o lee su QR.")),
        el("section", {class: "panel center"}, status, code,
            el("div", {class: "row"}, enter, leave),
            el("div", {}, scan),
            message,
            el("a", {href: "fichaje://abrir"}, "Abrir la aplicación de escritorio")));
}
