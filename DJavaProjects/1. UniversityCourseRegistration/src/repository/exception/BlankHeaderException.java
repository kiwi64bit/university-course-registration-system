package repository.exception;

public class BlankHeaderException extends InvalidHeaderException {
    public BlankHeaderException(String tableName, String header) {
        super(tableName, header, "Blank header '%s'.".formatted(header));
    }
}