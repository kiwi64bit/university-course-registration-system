package repository.exception;

public class UserNotFoundException extends CsvTableException {

    public UserNotFoundException(String username) {
        super("User does not exist: " + username);
    }
}