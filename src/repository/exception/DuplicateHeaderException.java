package repository.exception;

public class DuplicateHeaderException extends InvalidHeaderException {
    public DuplicateHeaderException(String tableName, String header) {
        super(tableName, header, "Duplicate header '%s'.".formatted(header));
    }
}
