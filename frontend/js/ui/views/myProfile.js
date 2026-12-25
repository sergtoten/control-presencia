import {el} from "../dom.js";
import {pageLayout} from "../layout.js";
import {run} from "../controls.js";
import {formatDate} from "../../application/scheduleForms.js";

const LINES = [["name", "Nombre"], ["dni", "DNI"], ["email", "Correo"], ["position", "Cargo"],
    ["employeeNumber", "Número de empleado"], ["workplace", "Centro de trabajo"],
    ["contractType", "Tipo de contrato"], ["hireDate", "Fecha de alta"]];

export function myProfileView({organization, personId, presence, onSignOut, onExpired}) {
    const message = el("p", {class: "message", role: "alert"});
    const card = el("section", {class: "panel"}, el("p", {class: "muted"}, "Cargando…"));

    run(message, onExpired, async () => {
        const record = await presence.record(organization.organizationId, personId);
        card.replaceChildren(el("dl", {class: "record"}, LINES.flatMap(([key, label]) => {
            const value = record[key] && (key === "hireDate" ? formatDate(record[key]) : record[key]);
            return [el("dt", {}, label), el("dd", {}, value ?? "Sin rellenar")];
        })));
    });

    return pageLayout({organization, onSignOut},
        el("div", {}, el("h1", {}, "Mi ficha"), el("p", {class: "muted"}, "Si algo está mal, pídele al administrador que lo corrija.")),
        message,
        card);
}
