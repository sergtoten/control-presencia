import {el} from "./dom.js";

export function download(name, text, type) {
    const url = URL.createObjectURL(new Blob([text], {type}));
    el("a", {href: url, download: name}).click();
    URL.revokeObjectURL(url);
}
