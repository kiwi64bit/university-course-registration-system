package repository.exception;

public class BlankPrimaryKeyException extends InvalidPrimaryKeyException {
    public BlankPrimaryKeyException(String tableName, String primaryKeyValue) {
        super(tableName, primaryKeyValue, "Blank primary key '%s'.".formatted(primaryKeyValue));
    }
}