import {el} from "../dom.js";
import {pageLayout} from "../layout.js";
import {journey} from "./journey.js";

export function myDayView({organization, personId, presence, onSignOut, onExpired}) {
    return pageLayout({organization, onSignOut},
        el("div", {}, el("h1", {}, "Mi jornada"), el("p", {class: "muted"}, "Lo que has fichado y cómo va respecto a tu horario.")),
        ...journey({organizationId: organization.organizationId, personId, presence, onExpired}).nodes);
}
