export function httpPunching(http) {
    return {
        status: (organizationId, personId) => http.get(`/organizations/${organizationId}/people/${personId}/status`),
        punch: (organizationId, punch) => http.post(`/organizations/${organizationId}/punches`, punch)
    };
}
