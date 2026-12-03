package repository.exception;

public class InvalidUsernameException extends CsvTableException {

    public InvalidUsernameException() {
        super("Username is required.");
    }
}