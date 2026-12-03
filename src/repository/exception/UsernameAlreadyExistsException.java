package repository.exception;

public class UsernameAlreadyExistsException extends CsvTableException {

    public UsernameAlreadyExistsException(String username) {
        super("Username already exists: " + username);
    }
}