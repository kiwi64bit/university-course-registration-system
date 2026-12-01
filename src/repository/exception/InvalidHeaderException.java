package repository.exception;

public class InvalidHeaderException extends CsvTableException {
    private final String header;

    public InvalidHeaderException(String tableName, String header, String reason) {
        super(tableName, reason);
        this.header = header;
    }

    public String getHeader() {
        return header;
    }
}