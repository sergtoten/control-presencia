import {el} from "../dom.js";
import {pageLayout} from "../layout.js";
import {field, run} from "../controls.js";
import {today, monthRange} from "../../application/calendar.js";
import {toCsv} from "../../application/csv.js";
import {download} from "../download.js";

const COLUMNS = ["Persona", "Días con fichaje", "Entradas", "Salidas", "Fichajes por QR", "Fichajes por código", "Rechazados", "Incidencias"];

const table = (headers, rows) => el("table", {class: "punches"},
    el("thead", {}, el("tr", {}, headers.map(header => el("th", {}, header)))),
    el("tbody", {}, rows.map(row => el("tr", {}, row.map(cell => el("td", {}, String(cell)))))));

// Suma, por persona, las filas diarias del mart.
function totalsByPerson({attendance, incidents}) {
    const people = new Map();
    const of = personId => {
        if (!people.has(personId)) people.set(personId, {days: 0, entries: 0, exits: 0, qr: 0, code: 0, rejected: 0, incidents: 0});
        return people.get(personId);
    };
    for (const row of attendance) {
        const total = of(row.personId);
        if (row.entries > 0) total.days++;
        total.entries += row.entries;
        total.exits += row.exits;
        total.qr += row.qrPunches;
        total.code += row.codePunches;
        total.rejected += row.rejected;
    }
    for (const row of incidents) of(row.personId).incidents += row.total;
    return people;
}

export function summaryView({organization, presence, analytics, onSignOut, onExpired}) {
    const id = organization.organizationId;
    const message = el("p", {class: "message", role: "alert"});
    const content = el("div", {class: "list"});
    const now = today();
    const picker = field("Mes", {type: "month", value: now.slice(0, 7), max: now.slice(0, 7), onchange: () => load()});

    let report = null;
    const exportButton = el("button", {type: "button", disabled: true, onclick: () =>
        download(`resumen-${report.month}.csv`, toCsv([COLUMNS, ...report.rows]), "text/csv;charset=utf-8")},
        "Exportar a CSV (Excel)");

    const load = () => run(message, onExpired, async () => {
        exportButton.disabled = true;
        const value = picker.querySelector("input").value;
        const range = value && monthRange(value, now);
        if (!range) return content.replaceChildren(el("p", {class: "muted"}, "No hay datos de ese mes."));
        const [summary, team] = await Promise.all([analytics.summary(id, range.from, range.to), presence.team(id)]);
        const names = new Map(team.map(person => [person.personId, person.name]));
        const rows = [...totalsByPerson(summary)].map(([personId, total]) =>
            [names.get(personId) ?? "Ya no está en la organización", total.days, total.entries, total.exits, total.qr, total.code,
                total.rejected, total.incidents]);
        const activity = new Map();
        for (const row of summary.activity) activity.set(row.eventType, (activity.get(row.eventType) ?? 0) + row.total);

        report = {month: value, rows};
        exportButton.disabled = rows.length === 0;

        content.replaceChildren(
            el("h2", {}, "Por persona"),
            rows.length
                ? table(COLUMNS, rows)
                : el("p", {class: "muted"}, "Nadie ha fichado ni tiene incidencias en ese mes."),
            el("h2", {}, "Actividad registrada"),
            table(["Qué ha pasado", "Veces"], [...activity].map(([type, total]) => [ACTIVITY[type] ?? type, total])));
    });

    load();

    return pageLayout({organization, onSignOut},
        el("div", {}, el("h1", {}, "Resumen"), el("p", {class: "muted"}, "Totales del mes, calculados a partir del registro de actividad.")),
        message,
        el("section", {class: "panel scroll-x"}, picker, el("div", {}, exportButton), content));
}

const ACTIVITY = {
    OrganizationCreated: "Organización creada",
    MemberAdded: "Persona añadida",
    MemberRoleChanged: "Cambio de rol",
    MemberRemoved: "Persona quitada",
    ScheduleDefined: "Horario creado",
    ScheduleAssigned: "Horario asignado",
    AssignmentRemoved: "Asignación borrada",
    ExceptionAdded: "Festivo o cambio puntual",
    ExceptionRemoved: "Cambio puntual borrado",
    ClockCodeGenerated: "Código de fichaje generado",
    ClockRecorded: "Fichaje",
    ClockRejected: "Fichaje rechazado",
    EmployeeSaved: "Ficha guardada",
    IncidentRegistered: "Incidencia registrada"
};
