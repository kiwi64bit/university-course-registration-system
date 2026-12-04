package service.exception;

import repository.exception.CsvTableException;

public class InvalidRoleException extends CsvTableException {

    public InvalidRoleException() {
        super("Invalid user role.");
    }
}
