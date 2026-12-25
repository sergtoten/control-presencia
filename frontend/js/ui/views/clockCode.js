import {el} from "../dom.js";
import {pageLayout} from "../layout.js";
import {run} from "../controls.js";
import {qrImage} from "../qrImage.js";

export function clockCodeView({organization, codes, onSignOut, onExpired}) {
    const message = el("p", {class: "message", role: "alert"});
    const code = el("p", {class: "big-code"}, "––– –––");
    const remaining = el("p", {class: "muted"}, "Pulsa el botón para generar un código.");
    const picture = el("div", {});
    let timer;

    const countDown = expiresAt => {
        clearInterval(timer);
        const tick = () => {
            const seconds = Math.ceil((new Date(expiresAt) - Date.now()) / 1000);
            // La vista ya no está en pantalla o el código ha caducado.
            if (!code.isConnected || seconds <= 0) {
                clearInterval(timer);
                code.textContent = "––– –––";
                picture.replaceChildren();
                remaining.textContent = "El código ha caducado. Genera otro.";
                return;
            }
            remaining.textContent = `Vale durante ${seconds} segundos más.`;
        };
        timer = setInterval(tick, 1000);
        tick();
    };

    const generate = () => run(message, onExpired, async () => {
        const issued = await codes.generate(organization.organizationId);
        code.textContent = `${issued.code.slice(0, 3)} ${issued.code.slice(3)}`;
        picture.replaceChildren(qrImage(issued.code));
        countDown(issued.expiresAt);
    });

    return pageLayout({organization, onSignOut},
        el("div", {}, el("h1", {}, "Código de fichaje"),
            el("p", {class: "muted"}, "Enseña el número o el QR a quien vaya a fichar.")),
        el("section", {class: "panel center"}, picture, code, remaining,
            el("div", {}, el("button", {type: "button", onclick: generate}, "Generar código")),
            message));
}
