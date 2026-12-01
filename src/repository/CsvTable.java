package repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.*;

public class CsvTable {
    public static final Path DEFAULT_DIRECTORY = Path.of("./tables");

    private final String name;
    private final Path filePath;
    private final List<String> headers;
    private final List<Map<String, String>> records;
    private final String primaryKey;

    private CsvTable(String name, Path filePath, List<String> headers, List<List<String>> rows) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.filePath = Objects.requireNonNull(filePath, "filePath must not be null");
        this.headers = List.copyOf(headers);
        this.primaryKey = headers.getFirst();
        this.records = new ArrayList<>(rows.size());

        Set<String> seenPrimaryKeys = new HashSet<>(rows.size());
        for (List<String> row : rows) {
            Map<String, String> record = listToMap(row);
            String validatedPrimaryKey = validatePrimaryKey(record.get(primaryKey));
            if (!seenPrimaryKeys.add(validatedPrimaryKey))
                throw new IllegalArgumentException("Duplicate primary key '%s' in table '%s'.".formatted(validatedPrimaryKey, name));
            this.records.add(record);
        }
    }

    public static CsvTable open(String name) throws IOException {
        return open(name, DEFAULT_DIRECTORY);
    }

    public static CsvTable open(String name, Path directory) throws IOException {
        Objects.requireNonNull(directory, "directory must not be null");
        Path filePath = resolveFilePath(name, directory);

        if (!Files.exists(filePath))
            throw new NoSuchFileException(filePath.toString(), null,
                    "Table '%s' does not exist.".formatted(filePath.toAbsolutePath()));

        List<List<String>> parsed = readCsv(filePath);
        if (parsed.isEmpty())
            throw new IOException("Table file is empty: " + filePath.toAbsolutePath());

        List<String> headers = sanitizeHeaders(parsed.getFirst());
        validateHeaders(headers);
        List<List<String>> rows = parsed.subList(1, parsed.size());
        return new CsvTable(name, filePath, headers, rows);
    }

    public static CsvTable create(String name, List<String> headers) throws IOException {
        return create(name, DEFAULT_DIRECTORY, headers);
    }

    public static CsvTable create(String name, Path directory, List<String> headers) throws IOException {
        Objects.requireNonNull(directory, "directory must not be null");
        Objects.requireNonNull(headers, "headers must not be null");
        List<String> sanitizedHeaders = sanitizeHeaders(headers);
        validateHeaders(sanitizedHeaders);

        Path filePath = resolveFilePath(name, directory);
        Path parent = filePath.getParent();
        if (parent != null)
            Files.createDirectories(parent);

        String headerLine = formatCsvLine(sanitizedHeaders) + System.lineSeparator();
        Files.writeString(filePath, headerLine, StandardCharsets.UTF_8);

        return new CsvTable(name, filePath, sanitizedHeaders, List.of());
    }

    public void save() throws IOException {
        Path parent = filePath.getParent();
        if (parent != null)
            Files.createDirectories(parent);

        List<String> lines = new ArrayList<>(records.size() + 1);
        lines.add(formatCsvLine(headers));
        for (Map<String, String> record : records)
            lines.add(formatCsvLine(mapToList(record)));
        Files.write(filePath, lines, StandardCharsets.UTF_8);
    }

    public boolean isRecordExists(String primaryKeyValue) {
        Objects.requireNonNull(primaryKeyValue, "key must not be null");
        String sanitizedKey = sanitize(primaryKeyValue);
        for (Map<String, String> record : records)
            if (record.get(primaryKey).equals(sanitizedKey))
                return true;
        return false;
    }

    public Map<String, String> getRecord(String primaryKeyValue) {
        Map<String, String> record = findInternalRecord(primaryKeyValue);
        return Map.copyOf(record);
    }

    public void addRecord(Map<String, String> record) {
        Objects.requireNonNull(record, "record must not be null");
        validateKeys(record.keySet());

        String primaryKeyValue = validatePrimaryKey(record.get(primaryKey));
        if (isRecordExists(primaryKeyValue))
            throw new IllegalArgumentException("a record with primary key '%s' already exists.".formatted(primaryKeyValue));

        Map<String, String> normalized = new HashMap<>(headers.size());
        for (String header : headers)
            normalized.put(header, sanitize(record.get(header)));
        records.add(normalized);
    }

    public void updateRecord(String primaryKeyValue, Map<String, String> updates) {
        Objects.requireNonNull(primaryKeyValue, "primaryKeyValue must not be null");
        Objects.requireNonNull(updates, "updates must not be null");
        Map<String, String> record = findInternalRecord(primaryKeyValue);

        validateKeys(updates.keySet());
        if (updates.containsKey(primaryKey))
            throw new IllegalArgumentException("you cannot update the primary key.");

        for (String key : updates.keySet())
            record.put(key, sanitize(updates.get(key)));
    }

    public boolean deleteRecord(String primaryKeyValue) {
        Objects.requireNonNull(primaryKeyValue, "key must not be null");
        return records.removeIf(record -> record.get(primaryKey).equals(sanitize(primaryKeyValue)));
    }

    public String getName() {
        return name;
    }

    public Path getFilePath() {
        return filePath;
    }

    public List<String> getHeaders() {
        return List.copyOf(headers);
    }

    public List<Map<String, String>> getRecords() {
        List<Map<String, String>> copy = new ArrayList<>(records.size());
        for (Map<String, String> row : records)
            copy.add(Map.copyOf(row));
        return copy;
    }

    @Override
    public String toString() {
        return AsciiTableFormatter.format(headers, records);
    }

    private Map<String, String> findInternalRecord(String primaryKeyValue) {
        Objects.requireNonNull(primaryKeyValue, "key must not be null");
        String sanitizedKey = sanitize(primaryKeyValue);
        for (Map<String, String> record : records)
            if (record.get(primaryKey).equals(sanitizedKey))
                return record;
        throw new IllegalArgumentException("no record with primary key '%s' was found.".formatted(primaryKeyValue));
    }

    private Map<String, String> listToMap(List<String> row) {
        Objects.requireNonNull(row, "row must not be null");
        Map<String, String> map = new HashMap<>(headers.size());

        for (int col = 0; col < headers.size(); col++) {
            String key = headers.get(col);
            String value = sanitize(col < row.size() ? row.get(col) : null);
            map.put(key, value);
        }

        return map;
    }

    private List<String> mapToList(Map<String, String> record) {
        Objects.requireNonNull(record, "record must not be null");
        List<String> list = new ArrayList<>(headers.size());

        for (String key : headers) {
            String value = sanitize(record.get(key));
            list.add(value);
        }

        return list;
    }

    private void validateKeys(Collection<String> keys) {
        for (String key : keys)
            validateColumn(key);
    }

    private void validateColumn(String columnName) {
        if (!headers.contains(columnName))
            throw new IllegalArgumentException("Unknown column: " + columnName);
    }

    private static String validatePrimaryKey(String value) {
        String sanitized = sanitize(value);
        if (sanitized.isBlank())
            throw new IllegalArgumentException("Primary key must not be blank.");
        return sanitized;
    }

    private static void validateHeaders(List<String> headers) {
        if (headers.isEmpty())
            throw new IllegalArgumentException("headers must not be empty");

        Set<String> seen = new HashSet<>(headers.size());
        for (String key : headers) {
            if (key.isBlank())
                throw new IllegalArgumentException("headers must not be blank nor null");
            if (!seen.add(key))
                throw new IllegalArgumentException("duplicate keys in headers: " + key);
        }
    }

    private static List<String> sanitizeHeaders(List<String> headers) {
        List<String> sanitizedHeaders = new ArrayList<>(headers.size());
        for (String header : headers)
            sanitizedHeaders.add(sanitize(header));
        return sanitizedHeaders;
    }

    private static Path resolveFilePath(String name, Path directory) {
        Objects.requireNonNull(name, "name must not be null");
        if (name.isBlank())
            throw new IllegalArgumentException("name must not be blank");
        String fileName = name.endsWith(".csv") ? name : name + ".csv";
        return directory.resolve(fileName);
    }

    private static List<List<String>> readCsv(Path filePath) throws IOException {
        List<List<String>> records = new ArrayList<>();
        for (String line : Files.readAllLines(filePath, StandardCharsets.UTF_8)) {
            if (line.isBlank())
                continue;
            records.add(parseCsvLine(line));
        }
        return records;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        for (String value : line.split(",", -1))
            values.add(sanitize(value));
        return values;
    }

    private static String formatCsvLine(List<String> fields) {
        return String.join(",", fields);
    }

    private static String sanitize(String value) {
        return value == null ? "" : value.trim();
    }
}