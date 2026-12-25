export function sessionUseCases(accounts, sessionStore) {
    return {
        current: () => sessionStore.load(),

        async signIn(identifier, password) {
            const {token, personId} = await accounts.login(identifier, password);
            sessionStore.save({token, personId, organization: null});
        },

        register: person => accounts.register(person),

        async signOut() {
            // Aunque el servidor ya no reconozca el token, el navegador lo olvida.
            try {
                await accounts.logout();
            } finally {
                sessionStore.clear();
            }
        },

        choose(organization) {
            sessionStore.save({...sessionStore.load(), organization});
        },

        forget: () => sessionStore.clear()
    };
}
