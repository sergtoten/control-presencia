import {el} from "./dom.js";
import {icon} from "./icons.js";
import {ROLE_NAMES} from "../application/sections.js";

export function accessLayout(...content) {
    return el("main", {class: "access"},
        el("div", {class: "access-card"},
            el("aside", {class: "access-side"},
                icon("clock"),
                el("h1", {}, "Control de presencia"),
                el("p", {}, "Ficha, consulta tu jornada y organiza los horarios de tu equipo en un solo sitio.")),
            el("section", {class: "access-form"}, content)));
}

export function pageLayout({organization, onSignOut}, ...content) {
    return [
        el("header", {class: "topbar"},
            // Sin organización no hay menú al que volver: solo el título.
            organization
                ? el("a", {class: "brand", href: "#/menu", title: "Menú principal", "aria-label": "Menú principal"}, icon("home"))
                : el("span", {class: "brand-title"}, "Control de presencia"),
            el("div", {class: "topbar-actions"},
                organization && el("strong", {}, organization.name),
                organization && el("span", {class: "badge"}, ROLE_NAMES[organization.role]),
                organization && el("a", {class: "link", href: "#/organizations"}, "Cambiar organización"),
                el("button", {class: "secondary", type: "button", onclick: onSignOut}, "Salir"))),
        el("main", {class: "page"}, content)
    ];
}

export function tile({href, iconName, title, description, onclick}) {
    const attributes = {class: "tile", href};
    if (onclick) attributes.onclick = onclick;
    return el("a", attributes,
        el("span", {class: "tile-icon"}, icon(iconName)),
        el("strong", {}, title),
        el("span", {}, description));
}
