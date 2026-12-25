export function httpClockCodes(http) {
    return {generate: organizationId => http.post(`/organizations/${organizationId}/codes`)};
}
