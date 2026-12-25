export function httpAccounts(http) {
    return {
        register: ({dni, name, email, password}) => http.post("/register", {dni, name, email, password}),
        login: (identifier, password) => http.post("/login", {identifier, password}),
        logout: () => http.post("/logout")
    };
}
