package repository.exception;

public class CsvTableException extends RuntimeException {
    private final String tableName;

    public CsvTableException(String message) {
        super(message);
        this.tableName = null;
    }

    public CsvTableException(String tableName, String message) {
        super(tableName != null ? "[%s] %s".formatted(tableName, message) : message);
        this.tableName = tableName;
    }

    public CsvTableException(String tableName, String message, Throwable cause) {
        super(tableName != null ? "[%s] %s".formatted(tableName, message) : message, cause);
        this.tableName = tableName;
    }

    public String getTableName() {
        return tableName;
    }
}
