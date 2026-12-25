// La lista de personas junta dos fuentes: el rol (organización) y los datos (fichas).
export function peopleUseCases(people) {
    return {
        async list(organizationId) {
            const [members, records] = await Promise.all([people.members(organizationId), people.records(organizationId)]);
            const byId = new Map(records.map(record => [record.personId, record]));
            return members
                .map(member => ({...byId.get(member.personId), personId: member.personId, role: member.role}))
                .sort((a, b) => (a.name ?? "").localeCompare(b.name ?? "", "es"));
        },
        add: (organizationId, dni, role) => people.add(organizationId, dni.trim().toUpperCase(), role),
        changeRole: people.changeRole,
        remove: people.remove,
        saveRecord: people.saveRecord
    };
}
