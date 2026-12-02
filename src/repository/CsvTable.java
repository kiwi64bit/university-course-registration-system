package repository;

import repository.exception.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.*;
import java.util.function.Predicate;

public class CsvTable {
    public static final Path DEFAULT_DIRECTORY = Path.of("./tables");

    private final String name;
    private final Path filePath;
    private final List<String> headers;
    private final List<Map<String, String>> records;
    private final String primaryKey;

    private CsvTable(String name, Path filePath, List<String> headers, List<List<String>> rows) {
        this.name = name;
        this.filePath = filePath;
        this.headers = List.copyOf(headers);
        this.primaryKey = headers.getFirst();
        this.records = new ArrayList<>(rows.size());

        for (List<String> row : rows) {
            Map<String, String> record = listToMap(row);
            validateRecord(record);
            validatePrimaryKey(record.get(primaryKey));
            this.records.add(record);
        }
    }

    public static CsvTable open(String name) throws IOException {
        return open(name, DEFAULT_DIRECTORY);
    }

    public static CsvTable open(String name, Path directory) throws IOException {
        Path filePath = resolveFilePath(name, directory);

        if (!Files.exists(filePath)) {
            throw new NoSuchTableException(name, directory.toAbsolutePath().toString());
        }

        List<List<String>> parsed = readCsv(filePath);
        if (parsed.isEmpty()) {
            throw new MissingHeadersException(name);
        }

        List<String> headers = parsed.getFirst();
        validateHeaders(name, headers);
        List<List<String>> rows = parsed.subList(1, parsed.size());
        return new CsvTable(name, filePath, headers, rows);
    }

    public static CsvTable create(String name, List<String> headers) throws IOException {
        return create(name, DEFAULT_DIRECTORY, headers);
    }

    public static CsvTable create(String name, Path directory, List<String> headers) throws IOException {
        Path filePath = resolveFilePath(name, directory);
        validateHeaders(name, headers);

        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        String headerLine = formatCsvLine(headers) + System.lineSeparator();
        try {
            Files.writeString(filePath, headerLine, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE);
        } catch (FileAlreadyExistsException e) {
            throw new TableAlreadyExistsException(name, directory.toAbsolutePath().toString(), e);
        }

        return new CsvTable(name, filePath, headers, List.of());
    }

    public void save() throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        List<String> lines = new ArrayList<>(records.size() + 1);
        lines.add(formatCsvLine(headers));
        for (Map<String, String> record : records) {
            lines.add(formatCsvLine(mapToList(record)));
        }
        Files.write(filePath, lines, StandardCharsets.UTF_8);
    }

    public boolean containsRecord(String key) {
        for (Map<String, String> record : records) {
            if (record.get(primaryKey).equals(key)) {
                return true;
            }
        }
        return false;
    }

    public Map<String, String> getRecord(String primaryKeyValue) {
        Map<String, String> record = findInternalRecord(primaryKeyValue);
        return Map.copyOf(record);
    }

    public List<Map<String, String>> find(Predicate<Map<String, String>> condition) {
        List<Map<String, String>> result = new ArrayList<>();
        for (Map<String, String> record : records) {
            if (condition.test(record)) {
                result.add(Map.copyOf(record));
            }
        }
        return result;
    }

    public void addRecord(Map<String, String> record) {
        String key = record.get(primaryKey);
        validatePrimaryKey(key);
        validateRecord(record);
        Map<String, String> normalized = new HashMap<>(headers.size());
        for (String header : headers) {
            String v = record.get(header);
            normalized.put(header, v == null ? "" : v);
        }
        records.add(normalized);
    }

    public void updateRecord(String primaryKeyValue, Map<String, String> updates) {
        Map<String, String> record = findInternalRecord(primaryKeyValue);
        validateRecord(record);
        if (updates.containsKey(primaryKey)) {
            throw new CsvTableException(name, "Cannot update a primary key.");
        }
        for (String key : updates.keySet()) {
            validateToken(name, updates.get(key), "Value");
            record.put(key, record.get(key) == null ? "" : updates.get(key));
        }
    }

    public boolean deleteRecord(String key) {
        return records.removeIf(record -> record.get(primaryKey).equals(key));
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
        for (Map<String, String> row : records) {
            copy.add(Map.copyOf(row));
        }
        return copy;
    }

    @Override
    public String toString() {
        return AsciiTableFormatter.format(headers, records);
    }

    private Map<String, String> findInternalRecord(String key) {
        for (Map<String, String> record : records) {
            if (record.get(primaryKey).equals(key)) {
                return record;
            }
        }
        throw new RecordNotFoundException(name, key);
    }

    private Map<String, String> listToMap(List<String> row) {
        Map<String, String> map = new HashMap<>(headers.size());
        for (int col = 0; col < headers.size(); col++) {
            String value = col < row.size() ? row.get(col) : "";
            validateToken(name, value, "Value");
            map.put(headers.get(col), value);
        }
        return map;
    }

    private List<String> mapToList(Map<String, String> record) {
        List<String> list = new ArrayList<>(headers.size());
        for (String key : headers) {
            String value = record.get(key);
            list.add(value);
        }
        return list;
    }

    private void validateKey(String key) {
        if (!headers.contains(key)) {
            throw new UnknownColumnException(name, key);
        }
    }

    private void validatePrimaryKey(String key) {
        if (key == null || key.isBlank()) {
            throw new BlankPrimaryKeyException(name, key);
        }
        if (containsRecord(key)) {
            throw new DuplicatePrimaryKeyException(name, key);
        }
    }

    private void validateRecord(Map<String, String> record) {
        for (String key : record.keySet()) {
            validateKey(key);
            validateToken(name, record.get(key), "Value");
        }
    }

    private static void validateToken(String tableName, String value, String kind) {
        if (value == null) {
            return;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == ',') {
                throw new InvalidCharacterException(tableName, value, kind, i);
            }
        }
    }

    private static void validateHeaders(String tableName, List<String> headers) {
        if (headers.isEmpty()) {
            throw new MissingHeadersException(tableName);
        }
        Set<String> seen = new HashSet<>(headers.size());
        for (String key : headers) {
            if (key == null || key.isEmpty()) {
                throw new BlankHeaderException(tableName, key);
            }
            validateToken(tableName, key, "Header");
            if (!seen.add(key)) {
                throw new DuplicateHeaderException(tableName, key);
            }
        }
    }

    private static Path resolveFilePath(String name, Path directory) {
        if (name.isBlank()) {
            throw new CsvTableException("Name must not be blank");
        }
        String fileName = name.endsWith(".csv") ? name : name + ".csv";
        return directory.resolve(fileName);
    }

    private static List<List<String>> readCsv(Path filePath) throws IOException {
        List<List<String>> records = new ArrayList<>();
        for (String line : Files.readAllLines(filePath, StandardCharsets.UTF_8)) {
            if (!line.isBlank()) {
                records.add(parseCsvLine(line));
            }
        }
        return records;
    }

    private static List<String> parseCsvLine(String line) {
        return new ArrayList<>(List.of(line.split(",", -1)));
    }

    private static String formatCsvLine(List<String> fields) {
        return String.join(",", fields);
    }
}