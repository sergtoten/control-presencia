export function httpSchedules(http) {
    const base = organizationId => `/organizations/${organizationId}`;
    return {
        list: organizationId => http.get(`${base(organizationId)}/schedules`),
        define: (organizationId, {name, type, days, slots}) => http.post(`${base(organizationId)}/schedules`,
            {name, type, days: JSON.stringify(days), slots: JSON.stringify(slots)}),
        assign: (organizationId, scheduleId, assignments) => http.post(`${base(organizationId)}/schedules/${scheduleId}/assignments`,
            {assignments: JSON.stringify(assignments)}),
        assignmentsOf: (organizationId, personId) => http.get(`${base(organizationId)}/people/${personId}/assignments`),
        removeAssignment: (organizationId, assignmentId) => http.delete(`${base(organizationId)}/assignments/${assignmentId}`),
        addException: (organizationId, {date, assigneeId, slots}) => http.post(`${base(organizationId)}/exceptions`,
            {date, assigneeId, slots: JSON.stringify(slots)}),
        removeException: (organizationId, exceptionId) => http.delete(`${base(organizationId)}/exceptions/${exceptionId}`)
    };
}
