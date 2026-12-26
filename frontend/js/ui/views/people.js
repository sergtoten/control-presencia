import {el} from "../dom.js";
import {pageLayout} from "../layout.js";
import {field, select, confirmButton, run, formRunner} from "../controls.js";
import {ROLE_NAMES} from "../../application/sections.js";

const roleOptions = current => Object.entries(ROLE_NAMES).reverse().map(([value, text]) => [value, text, value === current]);

const RECORD_FIELDS = [
    ["position", "Cargo", {maxlength: 100}],
    ["employeeNumber", "Número de empleado (opcional)", {maxlength: 30, required: false, placeholder: "Automático"}],
    ["workplace", "Centro de trabajo", {maxlength: 100}],
    ["contractType", "Tipo de contrato", {maxlength: 30}],
    ["hireDate", "Fecha de alta", {type: "date"}]
];

export function peopleView({organization, people, personId, navigate, onSignOut, onExpired}) {
    const id = organization.organizationId;
    const list = el("div", {class: "list"}, el("p", {class: "muted"}, "Cargando…"));
    const message = el("p", {class: "message", role: "alert"});

    const load = () => run(message, onExpired, async () => {
        list.replaceChildren(...(await people.list(id)).map(card));
    }, message.textContent);

    const act = async (action, success) => {
        let done = false;
        await run(message, onExpired, async () => {
            await action();
            done = true;
        }, success);
        if (done) {
            list.replaceChildren(...(await people.list(id)).map(card));
        }
        return done;
    };

    function card(person) {
        const editor = el("form", {class: "grid-form", hidden: "", onsubmit: event => {
                event.preventDefault();
                act(() => people.saveRecord(id, person.personId, Object.fromEntries(new FormData(event.target))), "Ficha guardada.");
            }},
            RECORD_FIELDS.map(([name, label, attributes]) => field(label, {name, value: person[name] ?? "", ...attributes})),
            el("button", {type: "submit"}, "Guardar ficha"));

        const role = el("select", {"aria-label": `Rol de ${person.name}`, onchange: async event => {
                const changed = await act(() => people.changeRole(id, person.personId, event.target.value), "Rol cambiado.");
                if (!changed) event.target.value = person.role;
                else if (person.personId === personId) navigate("#/organizations");
            }},
            roleOptions(person.role).map(([value, text, selected]) => el("option", {value, selected}, text)));

        return el("article", {class: "panel"},
            el("div", {class: "row"},
                el("div", {class: "grow"},
                    el("strong", {}, person.name ?? "Sin nombre"),
                    el("p", {class: "muted"}, [person.dni, person.email].filter(Boolean).join(" · ")),
                    el("p", {class: "muted"}, person.position
                        ? `${person.position} · nº ${person.employeeNumber} · ${person.workplace}`
                        : "Sin ficha todavía")),
                role,
                el("button", {type: "button", class: "secondary", onclick: () => editor.toggleAttribute("hidden")},
                    person.position ? "Editar ficha" : "Rellenar ficha"),
                person.personId !== personId && confirmButton("Quitar",
                    () => act(() => people.remove(id, person.personId), "Persona quitada."))),
            editor);
    }

    load();

    const addForm = el("form", {class: "inline-form", onsubmit: formRunner(message, onExpired, async form => {
            const {dni, role} = Object.fromEntries(new FormData(form));
            await people.add(id, dni, role);
            form.reset();
            list.replaceChildren(...(await people.list(id)).map(card));
        }, "Persona añadida.")},
        field("DNI de la persona", {name: "dni", maxlength: 9, placeholder: "12345678Z"}),
        select("Qué puede hacer", {name: "role"}, roleOptions("EMPLOYEE")),
        el("button", {type: "submit"}, "Añadir"));

    return pageLayout({organization, onSignOut},
        el("div", {}, el("h1", {}, "Personas"),
            el("p", {class: "muted"}, "Quién forma parte de la organización y los datos de cada uno.")),
        el("section", {class: "panel"},
            el("h2", {}, "Añadir a alguien"),
            el("p", {class: "muted"}, "La persona tiene que haberse registrado antes. El responsable ve al equipo; el administrador además lo gestiona."),
            addForm),
        message,
        list);
}
