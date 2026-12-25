// sessionStorage: la sesión se borra al cerrar la pestaña.
export function browserSessionStore(storage = window.sessionStorage) {
    const KEY = "session";
    return {
        load: () => JSON.parse(storage.getItem(KEY)),
        save: session => storage.setItem(KEY, JSON.stringify(session)),
        clear: () => storage.removeItem(KEY)
    };
}
