package repository.exception;

public class NoSuchTableException extends CsvTableException {
    public NoSuchTableException(String tableName, String directory) {
        super(tableName, "No such table in '%s' directory.".formatted(directory));
    }
}
