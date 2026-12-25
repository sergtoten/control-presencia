import {el} from "../dom.js";
import {pageLayout} from "../layout.js";
import {field, select, check, confirmButton, run, formRunner} from "../controls.js";
import {TYPES, WEEK, slotsFor, assignmentsFor, describe, formatDate} from "../../application/scheduleForms.js";

const TABS = [["templates", "1. Crear horarios"], ["assign", "2. Asignar a personas"], ["exceptions", "3. Festivos y cambios"]];

const weekdayChecks = () => el("fieldset", {class: "days"}, el("legend", {}, "Días de la semana"),
    WEEK.map(([value, label], index) => check(label, {name: "weekday", value, checked: index < 5 ? "" : null})));

const checkedValues = (form, name) => [...form.querySelectorAll(`input[name=${name}]:checked`)].map(input => input.value);

export function schedulesView(context) {
    const {organization, people, schedules, onSignOut, onExpired} = context;
    const id = organization.organizationId;
    const content = el("div", {class: "list"}, el("p", {class: "muted"}, "Cargando…"));
    const message = el("p", {class: "message", role: "alert"});
    const state = {tab: "templates", schedules: [], people: [], exceptions: []};

    const tabs = TABS.map(([key, label]) => el("button", {type: "button", "aria-pressed": String(key === state.tab),
        onclick: () => show(key)}, label));

    function show(tab) {
        state.tab = tab;
        tabs.forEach((button, index) => button.setAttribute("aria-pressed", String(TABS[index][0] === tab)));
        message.textContent = "";
        const panels = {templates, assign, exceptions};
        content.replaceChildren(...panels[tab]());
    }

    run(message, onExpired, async () => {
        [state.schedules, state.people] = await Promise.all([schedules.list(id), people.list(id)]);
        show(state.tab);
    });

    // ---------- 1. Plantillas ----------
    function templates() {
        let type = "CONTINUOUS";
        const rows = el("div", {class: "list"});
        const days = weekdayChecks();
        const addRow = el("button", {type: "button", class: "secondary", onclick: () => rows.append(row())}, "Añadir tramo");

        const time = (label, name, value) => field(label, {type: "time", name, value});
        const row = (name = "", start = "", end = "") => el("div", {class: "slot inline-form"},
            type === "SHIFTS" && field("Nombre del turno", {name: "name", value: name, maxlength: 50}),
            time("Empieza", "start", start),
            type !== "ON_CALL" && time("Termina", "end", end));

        const PRESETS = {
            CONTINUOUS: [["", "08:00", "15:00"]],
            SPLIT: [["", "10:00", "14:00"], ["", "17:00", "21:00"]],
            SHIFTS: [["Mañana", "07:00", "15:00"], ["Tarde", "15:00", "23:00"], ["Noche", "23:00", "07:00"]],
            ON_CALL: [["", "08:00"]]
        };

        const choose = next => {
            type = next;
            rows.replaceChildren(...PRESETS[type].map(values => row(...values)));
            days.hidden = !TYPES[type].weekly;
            addRow.hidden = type === "CONTINUOUS" || type === "ON_CALL";
        };

        const choices = el("div", {class: "choices"}, Object.entries(TYPES).map(([value, {label, example}]) =>
            el("label", {class: "choice"},
                el("input", {type: "radio", name: "type", value, checked: value === type ? "" : null, onchange: () => choose(value)}),
                el("strong", {}, label),
                el("span", {class: "muted"}, example))));
        choose(type);

        const form = el("form", {onsubmit: formRunner(message, onExpired, async target => {
                const slotRows = [...target.querySelectorAll(".slot")].map(node =>
                    Object.fromEntries([...node.querySelectorAll("input")].map(input => [input.name, input.value])));
                await schedules.define(id, {
                    name: target.elements.scheduleName.value,
                    type,
                    days: TYPES[type].weekly ? checkedValues(target, "weekday") : [],
                    slots: slotsFor(type, slotRows)
                });
                state.schedules = await schedules.list(id);
                show("templates");
            }, "Horario creado.")},
            field("Nombre del horario", {name: "scheduleName", maxlength: 100, placeholder: "Oficina de mañana"}),
            choices, rows, el("div", {}, addRow), days,
            el("button", {type: "submit"}, "Crear horario"));

        return [
            el("section", {class: "panel"}, el("h2", {}, "Horarios creados"),
                state.schedules.length
                    ? state.schedules.map(schedule => el("div", {class: "item"},
                        el("strong", {}, schedule.name),
                        el("span", {class: "badge"}, TYPES[schedule.type].label),
                        el("p", {class: "muted"}, describe(schedule))))
                    : el("p", {class: "muted"}, "Todavía no hay ninguno. Crea el primero aquí abajo.")),
            el("section", {class: "panel"}, el("h2", {}, "Nuevo horario"), form)
        ];
    }

    // ---------- 2. Asignaciones ----------
    function assign() {
        if (state.schedules.length === 0) {
            return [el("section", {class: "panel"}, el("p", {}, "Primero crea un horario en el paso 1."))];
        }
        const extra = el("div", {class: "list"});
        const scheduleField = select("Horario", {name: "schedule", onchange: () => showExtra()},
            state.schedules.map(schedule => [schedule.scheduleId, `${schedule.name} (${TYPES[schedule.type].label})`]));
        const current = () => state.schedules.find(schedule => schedule.scheduleId === scheduleField.querySelector("select").value)
            ?? state.schedules[0];

        function showExtra() {
            const schedule = current();
            extra.replaceChildren(...[
                schedule.type === "SHIFTS" && select("Turno", {name: "shift"},
                    schedule.slots.map(slot => [slot.name, `${slot.name} (${slot.start}–${slot.end})`])),
                !TYPES[schedule.type].weekly && weekdayChecks()
            ].filter(Boolean));
        }

        const form = el("form", {onsubmit: formRunner(message, onExpired, async target => {
                const schedule = current();
                await schedules.assign(id, schedule.scheduleId, assignmentsFor(schedule.type, {
                    people: checkedValues(target, "person"),
                    from: target.elements.from.value,
                    to: target.elements.to.value,
                    weekdays: checkedValues(target, "weekday"),
                    shift: target.elements.shift?.value
                }));
                target.reset();
                showExtra();
                await loadAssigned();
            }, "Horario asignado.")},
            scheduleField,
            el("fieldset", {class: "days"}, el("legend", {}, "¿A quién?"),
                state.people.map(person => check(person.name, {name: "person", value: person.personId}))),
            el("div", {class: "inline-form"},
                field("Desde", {type: "date", name: "from"}),
                field("Hasta", {type: "date", name: "to"})),
            extra,
            el("button", {type: "submit"}, "Asignar"));
        showExtra();

        const assigned = el("div", {class: "list"});
        const who = select("Ver lo asignado a", {onchange: () => loadAssigned()},
            state.people.map(person => [person.personId, person.name]));

        const loadAssigned = () => run(el("p"), onExpired, async () => {
            const person = who.querySelector("select").value;
            const found = await schedules.assignmentsOf(id, person);
            assigned.replaceChildren(...(found.length
                ? found.sort((a, b) => a.from.localeCompare(b.from)).map(assignmentRow)
                : [el("p", {class: "muted"}, "No tiene ningún horario asignado.")]));
        });

        const assignmentRow = assignment => el("div", {class: "item row"},
            el("div", {class: "grow"},
                el("strong", {}, state.schedules.find(schedule => schedule.scheduleId === assignment.scheduleId)?.name ?? "Horario"),
                assignment.shiftName && el("span", {class: "badge"}, assignment.shiftName),
                el("p", {class: "muted"}, assignment.from === assignment.to
                    ? formatDate(assignment.from)
                    : `Del ${formatDate(assignment.from)} al ${formatDate(assignment.to)}`)),
            confirmButton("Borrar", () => run(message, onExpired, async () => {
                await schedules.removeAssignment(id, assignment.assignmentId);
                await loadAssigned();
            }, "Asignación borrada.")));
        loadAssigned();

        return [
            el("section", {class: "panel"}, el("h2", {}, "Asignar un horario"), form),
            el("section", {class: "panel"}, el("h2", {}, "Horarios asignados"), who, assigned)
        ];
    }

    // ---------- 3. Excepciones ----------
    function exceptions() {
        const hours = el("div", {class: "inline-form", hidden: ""},
            field("Empieza", {type: "time", name: "start", required: null}),
            field("Termina", {type: "time", name: "end", required: null}));
        const kind = select("Qué pasa ese día", {name: "kind", onchange: event => {
                const special = event.target.value === "hours";
                hours.hidden = !special;
                hours.querySelectorAll("input").forEach(input => input.required = special);
            }},
            [["off", "No se trabaja"], ["hours", "Se trabaja con otro horario"]]);

        const form = el("form", {onsubmit: formRunner(message, onExpired, async target => {
                const {date, assigneeId, start, end} = Object.fromEntries(new FormData(target));
                const special = target.elements.kind.value === "hours";
                const {exceptionId} = await schedules.addException(id,
                    {date, assigneeId, slots: special ? [{start, end}] : []});
                const who = state.people.find(person => person.personId === assigneeId)?.name ?? "Todos";
                state.exceptions.push({exceptionId,
                    text: `${formatDate(date)} · ${who} · ${special ? `${start}–${end}` : "no se trabaja"}`});
                show("exceptions");
            }, "Guardado.")},
            field("Fecha", {type: "date", name: "date"}),
            select("A quién afecta", {name: "assigneeId"},
                [["", "A todos"], ...state.people.map(person => [person.personId, person.name])]),
            kind, hours,
            el("button", {type: "submit"}, "Guardar"));

        return [
            el("section", {class: "panel"}, el("h2", {}, "Festivo, baja o cambio puntual"),
                el("p", {class: "muted"}, "Sustituye al horario normal solo en esa fecha."), form),
            state.exceptions.length > 0 && el("section", {class: "panel"}, el("h2", {}, "Añadidos ahora"),
                state.exceptions.map(exception => el("div", {class: "item row"},
                    el("span", {class: "grow"}, exception.text),
                    confirmButton("Deshacer", () => run(message, onExpired, async () => {
                        await schedules.removeException(id, exception.exceptionId);
                        state.exceptions.splice(state.exceptions.indexOf(exception), 1);
                        show("exceptions");
                    })))))
        ].filter(Boolean);
    }

    return pageLayout({organization, onSignOut},
        el("div", {}, el("h1", {}, "Horarios"), el("p", {class: "muted"}, "Sigue los pasos en orden.")),
        el("div", {class: "switch tabs"}, tabs),
        message,
        content);
}
