export function httpPresence(http) {
    const person = (organizationId, personId) => `/organizations/${organizationId}/people/${personId}`;
    const between = (from, to) => `from=${from}&to=${to}`;
    return {
        report: (organizationId, personId, date) => http.get(`${person(organizationId, personId)}/report?date=${date}`),
        reports: (organizationId, personId, from, to) => http.get(`${person(organizationId, personId)}/reports?${between(from, to)}`),
        punches: (organizationId, personId, from, to) => http.get(`${person(organizationId, personId)}/punches?${between(from, to)}`),
        incidents: (organizationId, personId, from, to) => http.get(`${person(organizationId, personId)}/incidents?${between(from, to)}`),
        registerIncident: (organizationId, personId, incident) => http.post(`${person(organizationId, personId)}/incidents`, incident),
        expectedSlots: (organizationId, personId, date) => http.get(`${person(organizationId, personId)}/expected-slots?date=${date}`),
        record: (organizationId, personId) => http.get(`/organizations/${organizationId}/employees/${personId}`),
        team: organizationId => http.get(`/organizations/${organizationId}/employees`)
    };
}
