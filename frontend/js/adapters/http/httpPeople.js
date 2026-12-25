export function httpPeople(http) {
    const base = organizationId => `/organizations/${organizationId}`;
    return {
        members: organizationId => http.get(`${base(organizationId)}/members`),
        add: (organizationId, dni, role) => http.post(`${base(organizationId)}/members`, {dni, role}),
        changeRole: (organizationId, personId, role) => http.put(`${base(organizationId)}/members/${personId}/role`, {role}),
        remove: (organizationId, personId) => http.delete(`${base(organizationId)}/members/${personId}`),
        records: organizationId => http.get(`${base(organizationId)}/employees`),
        saveRecord: (organizationId, personId, record) => http.put(`${base(organizationId)}/employees/${personId}`, record)
    };
}
