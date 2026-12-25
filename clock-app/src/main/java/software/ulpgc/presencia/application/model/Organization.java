package software.ulpgc.presencia.application.model;

public record Organization(String organizationId, String name, String role) {

    public boolean canIssueCodes() {
        return role.equals("ADMIN") || role.equals("MANAGER");
    }

    @Override
    public String toString() {
        return name;
    }
}
