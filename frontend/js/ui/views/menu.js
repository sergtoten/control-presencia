import {el} from "../dom.js";
import {pageLayout, tile} from "../layout.js";
import {sectionsFor} from "../../application/sections.js";

export function menuView({organization, onSignOut}) {
    return pageLayout({organization, onSignOut},
        el("div", {}, el("h1", {}, "¿Qué quieres hacer?"), el("p", {class: "muted"}, "Pulsa sobre una opción.")),
        el("nav", {class: "tiles"}, sectionsFor(organization.role).map(section => tile({
            href: `#/section/${section.id}`, iconName: section.icon,
            title: section.title, description: section.description
        }))));
}

export function pendingSectionView({organization, onSignOut}, section) {
    return pageLayout({organization, onSignOut},
        el("section", {class: "panel"},
            el("h1", {}, section.title),
            el("p", {class: "muted"}, "Esta pantalla todavía está en construcción."),
            el("div", {}, el("a", {class: "button", href: "#/menu"}, "Volver al menú"))));
}
