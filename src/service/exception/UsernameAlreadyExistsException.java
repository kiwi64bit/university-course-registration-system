package service.exception;

import repository.exception.CsvTableException;

public class UsernameAlreadyExistsException extends CsvTableException {

    public UsernameAlreadyExistsException(String username) {
        super("Username already exists: " + username);
    }
}