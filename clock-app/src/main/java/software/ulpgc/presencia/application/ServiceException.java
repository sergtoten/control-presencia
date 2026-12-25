package software.ulpgc.presencia.application;

/** A request the server rejected (status) or never received (status 0). */
public class ServiceException extends RuntimeException {

    private final int status;

    public ServiceException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
