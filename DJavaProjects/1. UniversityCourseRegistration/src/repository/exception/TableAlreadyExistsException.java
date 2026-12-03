package repository.exception;

public class TableAlreadyExistsException extends CsvTableException {
    public TableAlreadyExistsException(String tableName, String directory, Throwable cause) {
        super(tableName, "Table already exists in '%s' directory.".formatted(directory), cause);
    }

    public TableAlreadyExistsException(String tableName, String directory) {
        super(tableName, "Table already exists in '%s' directory.".formatted(directory));
    }
}