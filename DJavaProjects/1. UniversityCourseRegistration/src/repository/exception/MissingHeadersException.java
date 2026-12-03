package repository.exception;

public class MissingHeadersException extends InvalidSchemaException {
    public MissingHeadersException(String tableName) {
        super(tableName, "Missing or empty headers.");
    }
}
