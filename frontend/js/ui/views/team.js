import {el} from "../dom.js";
import {pageLayout} from "../layout.js";
import {field, select, run, formRunner} from "../controls.js";
import {journey, statusBadge} from "./journey.js";
import {today, hours} from "../../application/calendar.js";
import {INCIDENT_TYPES} from "../../application/labels.js";

export function teamView({organization, presence, onSignOut, onExpired}) {
    const id = organization.organizationId;
    const message = el("p", {class: "message", role: "alert"});
    const list = el("div", {class: "list"});
    const content = el("div", {class: "list"});
    let request = 0;

    const picker = field("Día", {type: "date", value: today(), max: today(), onchange: () => load()});

    const load = () => run(message, onExpired, async () => {
        const mine = ++request;
        const date = picker.querySelector("input").value;
        if (!date) return;
        list.replaceChildren(el("p", {class: "muted"}, "Cargando…"));
        const team = await presence.team(id);
        const reports = await Promise.all(team.map(person => presence.report(id, person.personId, date)));
        if (mine !== request) return;
        list.replaceChildren(...team.map((person, index) => el("div", {class: "item row"},
            el("div", {class: "grow"},
                el("strong", {}, person.name),
                el("p", {class: "muted"}, `Trabajado ${hours(reports[index].workedMinutes)}`
                    + (reports[index].delayMinutes ? ` · retraso ${hours(reports[index].delayMinutes)}` : ""))),
            statusBadge(reports[index].status),
            el("button", {type: "button", class: "secondary", onclick: () => open(person)}, "Ver"))));
    });

    function overview() {
        content.replaceChildren(el("section", {class: "panel"}, el("h2", {}, "Cómo va el día"), picker, list));
        load();
    }

    function open(person) {
        const detail = journey({organizationId: id, personId: person.personId, presence, onExpired});
        const result = el("p", {class: "message", role: "alert"});
        const form = el("form", {onsubmit: formRunner(result, onExpired, async target => {
                await presence.registerIncident(id, person.personId, Object.fromEntries(new FormData(target)));
                target.reset();
                await detail.refresh();
            }, "Incidencia guardada.")},
            field("Fecha", {type: "date", name: "date", max: today()}),
            select("Tipo", {name: "type"}, Object.entries(INCIDENT_TYPES)),
            field("Qué pasó", {name: "description", maxlength: 500}),
            el("button", {type: "submit"}, "Guardar incidencia"));

        content.replaceChildren(
            el("div", {class: "row"},
                el("h2", {class: "grow"}, person.name),
                el("button", {type: "button", class: "secondary", onclick: overview}, "← Volver al equipo")),
            ...detail.nodes,
            el("section", {class: "panel"}, el("h2", {}, "Registrar una incidencia"), form, result));
        window.scrollTo(0, 0);
    }

    overview();

    return pageLayout({organization, onSignOut},
        el("div", {}, el("h1", {}, "Mi equipo"), el("p", {class: "muted"}, "Quién ha venido, quién falta y sus incidencias.")),
        message,
        content);
}
