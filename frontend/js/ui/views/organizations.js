import {el} from "../dom.js";
import {pageLayout, tile} from "../layout.js";
import {messageFor, submitting} from "../messages.js";
import {ROLE_NAMES} from "../../application/sections.js";

export function organizationsView({session, organizations, navigate, onSignOut, onExpired}) {
    const tiles = el("div", {class: "tiles"}, el("p", {class: "muted"}, "Cargando…"));
    const message = el("p", {class: "message", role: "alert"});

    const enter = organization => {
        session.choose(organization);
        navigate("#/menu");
    };

    const load = async () => {
        try {
            const mine = await organizations.mine();
            tiles.replaceChildren(...(mine.length
                ? mine.map(organization => tile({href: "#/menu", iconName: "building", title: organization.name,
                    description: ROLE_NAMES[organization.role], onclick: event => {
                        event.preventDefault();
                        enter(organization);
                    }}))
                : [el("p", {class: "muted"}, "Todavía no perteneces a ninguna. Crea la tuya o pide que te añadan con tu DNI.")]));
        } catch (error) {
            if (error.status === 401) return onExpired();
            tiles.replaceChildren(el("p", {class: "message"}, messageFor(error)));
        }
    };
    load();

    const form = el("form", {class: "inline-form", onsubmit: event => submitting(event, message, async ({name}) => {
            const {organizationId} = await organizations.create(name);
            enter({organizationId, name: name.trim(), role: "ADMIN"});
        })},
        el("label", {}, "Nombre de la organización", el("input", {name: "name", required: true, maxlength: 100})),
        el("button", {type: "submit"}, "Crear"));

    return pageLayout({onSignOut},
        el("div", {}, el("h1", {}, "Tus organizaciones"), el("p", {class: "muted"}, "Elige dónde quieres entrar.")),
        tiles,
        el("section", {class: "panel"},
            el("h2", {}, "Crear una organización"),
            el("p", {class: "muted"}, "Serás su administrador."),
            form,
            message));
}
