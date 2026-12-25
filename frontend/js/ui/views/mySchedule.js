import {el} from "../dom.js";
import {pageLayout} from "../layout.js";
import {run} from "../controls.js";
import {today, addDays, weekOf, longDay} from "../../application/calendar.js";

export function myScheduleView({organization, personId, presence, onSignOut, onExpired}) {
    const message = el("p", {class: "message", role: "alert"});
    const days = el("div", {class: "panel"});
    let anchor = today();
    let request = 0;

    const load = () => run(message, onExpired, async () => {
        const mine = ++request;
        days.replaceChildren(el("p", {class: "muted"}, "Cargando…"));
        const week = await Promise.all(weekOf(anchor)
            .map(date => presence.expectedSlots(organization.organizationId, personId, date)));
        if (mine !== request) return;
        days.replaceChildren(...week.map(day => el("div", {class: `item row ${day.date === today() ? "today" : ""}`},
            el("strong", {class: "grow capital"}, longDay(day.date)),
            day.slots.length
                ? day.slots.map(slot => el("span", {class: "badge good"},
                    `${slot.name ? `${slot.name} ` : ""}${slot.start}–${slot.end}`))
                : el("span", {class: "badge quiet"}, "Libre"))));
    });

    const move = (label, target) => el("button", {type: "button", class: "secondary", onclick: () => {
            anchor = target();
            load();
        }}, label);

    load();

    return pageLayout({organization, onSignOut},
        el("div", {}, el("h1", {}, "Mi horario"), el("p", {class: "muted"}, "Qué te toca trabajar cada día de la semana.")),
        el("div", {class: "row"},
            move("← Semana anterior", () => addDays(anchor, -7)),
            move("Esta semana", () => today()),
            move("Semana siguiente →", () => addDays(anchor, 7))),
        message,
        days);
}
