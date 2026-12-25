import {ServiceError} from "../../application/serviceError.js";

const BASE = "/api";

export function httpClient(sessionStore, fetchFn = (...args) => fetch(...args)) {
    async function request(method, path, form) {
        const session = sessionStore.load();
        const headers = session ? {Authorization: `Bearer ${session.token}`} : {};
        const body = form ? new URLSearchParams(form) : undefined;
        let response;
        try {
            response = await fetchFn(BASE + path, {method, headers, body});
        } catch {
            throw new ServiceError(0, "unreachable");
        }
        const data = await response.json().catch(() => ({}));
        if (!response.ok) throw new ServiceError(response.status, data.error ?? "unexpected error");
        return data;
    }

    return {
        get: path => request("GET", path),
        post: (path, form) => request("POST", path, form),
        put: (path, form) => request("PUT", path, form),
        delete: path => request("DELETE", path)
    };
}
