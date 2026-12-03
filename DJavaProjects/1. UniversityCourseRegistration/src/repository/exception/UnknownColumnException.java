package repository.exception;

public class UnknownColumnException extends CsvTableException {
    private final String columnName;

    public UnknownColumnException(String tableName, String columnName) {
        super(tableName, "Unknown column '%s'.".formatted(columnName));
        this.columnName = columnName;
    }

    public String getColumnName() {
        return columnName;
    }
}