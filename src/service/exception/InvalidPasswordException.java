package service.exception;

import repository.exception.CsvTableException;

public class InvalidPasswordException extends CsvTableException {

    public InvalidPasswordException() {
        super("Incorrect password. Please try again.");
    }

    public InvalidPasswordException(String message) {
        super(message);
    }
}