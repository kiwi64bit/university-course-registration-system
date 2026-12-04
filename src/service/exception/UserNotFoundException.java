package service.exception;

import repository.exception.CsvTableException;

public class UserNotFoundException extends CsvTableException {

    public UserNotFoundException(String username) {
        super("User does not exist: " + username);
    }
}