import {el} from "./dom.js";
import {qrMatrix} from "../application/qrCode.js";

const SCALE = 10;
const MARGIN = 4;

// Siempre negro sobre blanco, con margen, para que se lea bien.
export function qrImage(text) {
    const modules = qrMatrix(text);
    const side = (modules.length + MARGIN * 2) * SCALE;
    const canvas = el("canvas", {class: "qr", width: side, height: side, role: "img"});
    const context = canvas.getContext("2d");
    context.fillStyle = "#fff";
    context.fillRect(0, 0, side, side);
    context.fillStyle = "#000";
    modules.forEach((row, y) => row.forEach((dark, x) => {
        if (dark) context.fillRect((x + MARGIN) * SCALE, (y + MARGIN) * SCALE, SCALE, SCALE);
    }));
    return canvas;
}
