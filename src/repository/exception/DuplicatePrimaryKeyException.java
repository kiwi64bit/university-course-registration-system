package repository.exception;

public class DuplicatePrimaryKeyException extends InvalidPrimaryKeyException {
    public DuplicatePrimaryKeyException(String tableName, String primaryKeyValue) {
        super(tableName, primaryKeyValue, "Duplicate primary key '%s'.".formatted(primaryKeyValue));
    }
}