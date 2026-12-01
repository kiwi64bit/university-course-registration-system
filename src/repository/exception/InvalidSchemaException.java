package repository.exception;

public class InvalidSchemaException extends CsvTableException {
    public InvalidSchemaException(String tableName, String message) {
        super(tableName, message);
    }
}