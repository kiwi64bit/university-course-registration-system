package repository.exception;

public class InvalidRoleException extends CsvTableException {

    public InvalidRoleException() {
        super("Invalid user role.");
    }
}
