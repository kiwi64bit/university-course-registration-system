package repository.exception;

public class RecordNotFoundException extends CsvTableException {
    private final String primaryKeyValue;

    public RecordNotFoundException(String tableName, String primaryKeyValue) {
        super(tableName, "No record found with primary key '%s'.".formatted(primaryKeyValue));
        this.primaryKeyValue = primaryKeyValue;
    }

    public String getPrimaryKeyValue() {
        return primaryKeyValue;
    }
}
