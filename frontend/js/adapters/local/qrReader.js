// El lector de escritorio (Swing en modo "leer") entrega el código en este puerto del propio equipo.
const RELAY = "http://127.0.0.1:47613/code";
const OPEN_LINK = "clockin-qr://scan";

export function desktopQrReader({
    open = () => window.location.assign(OPEN_LINK),
    wait = () => new Promise(resolve => setTimeout(resolve, 1000)),
    attempts = 90
} = {}) {
    return {
        // Devuelve el código leído o null si el lector no llega a abrirse o se cierra sin leer.
        async read() {
            open();
            let connected = false;
            for (let attempt = 0; attempt < attempts; attempt++) {
                await wait();
                try {
                    const response = await fetch(RELAY, {cache: "no-store"});
                    connected = true;
                    if (response.status === 200) return (await response.json()).code;
                } catch {
                    if (connected) return null;
                }
            }
            return null;
        }
    };
}
