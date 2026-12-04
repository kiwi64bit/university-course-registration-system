package service.exception;

import repository.exception.CsvTableException;

public class InvalidUsernameException extends CsvTableException {

    public InvalidUsernameException() {
        super("Username is required.");
    }
}