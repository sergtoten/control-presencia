import {el} from "../dom.js";
import {field, run} from "../controls.js";
import {today, monthRange, longDay, timeOf, hours} from "../../application/calendar.js";
import {DAY_STATUS, INCIDENT_TYPES} from "../../application/labels.js";
import {pairsOf} from "../../application/punches.js";

export const statusBadge = status => el("span", {class: `badge ${DAY_STATUS[status].tone}`}, DAY_STATUS[status].text);

const figure = (label, value) => el("div", {class: "figure"}, el("strong", {}, value), el("span", {class: "muted"}, label));

const figures = report => el("div", {class: "figures"},
    figure("Trabajado", hours(report.workedMinutes)),
    figure("Previsto", hours(report.expectedMinutes)),
    figure("Retraso", hours(report.delayMinutes)),
    figure("Salidas antes y ausencias", hours(report.earlyDepartureMinutes)));

const ORIGINS = {QR: "QR", CODE: "código"};

const moment = (punch, missing) => punch
    ? [timeOf(punch.occurredAt), " ", el("small", {class: "muted"}, ORIGINS[punch.origin])]
    : el("span", {class: "muted"}, missing);

const punchTable = punches => el("table", {class: "punches"},
    el("thead", {}, el("tr", {}, el("th", {}, "Entrada"), el("th", {}, "Salida"), el("th", {}, "Tiempo"))),
    el("tbody", {}, pairsOf(punches).map(({entry, exit}) => el("tr", {},
        el("td", {}, moment(entry, "—")),
        el("td", {}, moment(exit, "todavía dentro")),
        el("td", {}, entry && exit
            ? hours(Math.floor((new Date(exit.occurredAt) - new Date(entry.occurredAt)) / 60000))
            : "")))));

// La jornada de una persona: hoy y el mes elegido. La usan "Mi jornada" y "Mi equipo".
export function journey({organizationId, personId, presence, onExpired}) {
    const message = el("p", {class: "message", role: "alert"});
    const current = el("div", {class: "list"}, el("p", {class: "muted"}, "Cargando…"));
    const month = el("div", {class: "list"});
    const now = today();
    const picker = field("Mes", {type: "month", value: now.slice(0, 7), max: now.slice(0, 7), onchange: () => loadMonth()});

    const loadToday = () => run(message, onExpired, async () => {
        const report = await presence.report(organizationId, personId, now);
        current.replaceChildren(el("div", {}, statusBadge(report.status)), figures(report));
    });

    const dayRow = (report, punches, incidents) => el("div", {class: "item"},
        el("div", {class: "row"},
            el("strong", {class: "grow capital"}, longDay(report.date)),
            statusBadge(report.status)),
        el("p", {class: "muted"}, [
            `Trabajado ${hours(report.workedMinutes)}`,
            report.delayMinutes > 0 && `retraso ${hours(report.delayMinutes)}`,
            report.status !== "ABSENT" && report.earlyDepartureMinutes > 0 && `salida antes ${hours(report.earlyDepartureMinutes)}`
        ].filter(Boolean).join(" · ")),
        punches.length > 0 && punchTable(punches),
        incidents.map(incident => el("p", {class: "note"},
            `${INCIDENT_TYPES[incident.type]}: ${incident.description}`)));

    const loadMonth = () => run(message, onExpired, async () => {
        const value = picker.querySelector("input").value;
        const range = value && monthRange(value, now);
        if (!range) return month.replaceChildren(el("p", {class: "muted"}, "No hay datos de ese mes."));

        const [reports, punches, incidents] = await Promise.all([
            presence.reports(organizationId, personId, range.from, range.to),
            presence.punches(organizationId, personId, range.from, range.to),
            presence.incidents(organizationId, personId, range.from, range.to)]);

        const total = key => reports.reduce((sum, report) => sum + report[key], 0);
        const rows = reports
            .map(report => ({report,
                punches: punches.filter(punch => today(new Date(punch.occurredAt)) === report.date),
                incidents: incidents.filter(incident => incident.date === report.date)}))
            .filter(day => day.report.status !== "NOT_SCHEDULED" || day.punches.length || day.incidents.length)
            .reverse();

        month.replaceChildren(
            figures({workedMinutes: total("workedMinutes"), expectedMinutes: total("expectedMinutes"),
                delayMinutes: total("delayMinutes"), earlyDepartureMinutes: total("earlyDepartureMinutes")}),
            ...(rows.length
                ? rows.map(day => dayRow(day.report, day.punches, day.incidents))
                : [el("p", {class: "muted"}, "No hay días de trabajo ni fichajes en ese mes.")]));
    });

    loadToday();
    loadMonth();

    return {
        refresh: () => Promise.all([loadToday(), loadMonth()]),
        nodes: [
            message,
            el("section", {class: "panel"}, el("h2", {}, "Hoy"), current),
            el("section", {class: "panel"}, el("h2", {}, "Por meses"), picker, month)
        ]
    };
}
