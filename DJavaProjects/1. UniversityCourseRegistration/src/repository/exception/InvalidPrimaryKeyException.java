package repository.exception;

public class InvalidPrimaryKeyException extends CsvTableException {
    private final String primaryKeyValue;

    public InvalidPrimaryKeyException(String tableName, String primaryKeyValue, String reason) {
        super(tableName, reason);
        this.primaryKeyValue = primaryKeyValue;
    }

    public String getPrimaryKeyValue() {
        return primaryKeyValue;
    }
}