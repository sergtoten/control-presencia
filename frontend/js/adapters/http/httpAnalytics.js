export function httpAnalytics(http) {
    return {
        summary: (organizationId, from, to) => http.get(`/organizations/${organizationId}/analytics?from=${from}&to=${to}`)
    };
}
