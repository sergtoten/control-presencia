export function httpOrganizations(http) {
    return {
        mine: () => http.get("/organizations"),
        create: name => http.post("/organizations", {name})
    };
}
