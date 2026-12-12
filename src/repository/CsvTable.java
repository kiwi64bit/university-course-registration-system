package repository;

import repository.exception.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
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
        List<List<String>> rows = parsed.subList(1, parsed.size());
        return new CsvTable(name, filePath, headers, rows);
    }

    public static CsvTable create(String name, List<String> headers) throws IOException {
        return create(name, DEFAULT_DIRECTORY, headers);
    }

    public static CsvTable create(String name, Path directory, List<String> headers) throws IOException {
        Path filePath = resolveFilePath(name, directory);

        if (Files.exists(filePath)) {
            throw new TableAlreadyExistsException(name, directory.toAbsolutePath().toString());
        }

        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        String headerLine = formatCsvLine(headers) + System.lineSeparator();
        Files.writeString(filePath, headerLine, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);

        return new CsvTable(name, filePath, headers, List.of());
    }

    public static CsvTable openOrCreate(String name, List<String> headers) throws IOException {
        return openOrCreate(name, DEFAULT_DIRECTORY, headers);
    }

    public static CsvTable openOrCreate(String name, Path directory, List<String> headers) throws IOException {
        try {
            return open(name, directory);
        } catch (NoSuchTableException | MissingHeadersException e) {
            return create(name, directory, headers);
        }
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

    public boolean hasRecord(String key) {
        for (Map<String, String> record : records) {
            if (record.get(primaryKey).equals(key)) {
                return true;
            }
        }
        return false;
    }

    public Map<String, String> getRecord(String key) {
        Map<String, String> record = findInternalRecord(key);
        return record != null ? Map.copyOf(record) : null;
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
            String value = record.get(header);
            normalized.put(header, value == null ? "" : value);
        }
        records.add(normalized);
    }

    public void updateRecord(String key, Map<String, String> updates) {
        Map<String, String> record = findInternalRecord(key);
        if (record == null) {
            throw new CsvTableException(name, "No record with key '%s' exists".formatted(key));
        }

        if (updates.containsKey(primaryKey) && !updates.get(primaryKey).equals(key)) {
            throw new InvalidPrimaryKeyException(name, primaryKey, "Cannot update a primary key.");
        }

        for (String uKey : updates.keySet()) {
            String value = updates.get(uKey);
            validateKey(uKey);
            validateValue(value);
            record.put(uKey, record.get(uKey) == null ? "" : value);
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
        return null;
    }

    private Map<String, String> listToMap(List<String> row) {
        Map<String, String> map = new HashMap<>(headers.size());
        for (int col = 0; col < headers.size(); col++) {
            String value = col < row.size() ? row.get(col) : "";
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

    private void validatePrimaryKey(String key) {
        if (key == null || key.isBlank()) {
            throw new BlankPrimaryKeyException(name, key);
        }
        if (hasRecord(key)) {
            throw new DuplicatePrimaryKeyException(name, key);
        }
    }

    private void validateKey(String key) {
        if (!headers.contains(key)) {
            throw new UnknownColumnException(name, key);
        }
    }

    private void validateRecord(Map<String, String> record) {
        for (String key : record.keySet()) {
            validateKey(key);
            validateValue(record.get(key));
        }
    }

    private void validateValue(String value) {
        if (value == null) {
            return;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == ',') {
                throw new InvalidCharacterException(name, value, "Value", i);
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
            if (line.isBlank()) continue;
            records.add(parseCsvLine(line));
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