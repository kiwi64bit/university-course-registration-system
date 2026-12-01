package repository.exception;

public class InvalidCharacterException extends CsvTableException {
    private final String value;

    public InvalidCharacterException(String tableName, String value, String kind, int index) {
        super(tableName, "%s '%s' contains forbidden character at index %d.".formatted(kind, value, index));
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}