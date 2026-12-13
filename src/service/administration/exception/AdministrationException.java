package service.administration.exception;

public class AdministrationException extends RuntimeException {
    public AdministrationException(String message) {
        super(message);
    }

    public AdministrationException(String message, Throwable e) {
        super(message, e);
    }
}
