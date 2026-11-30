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
    private final List<Map<String, String>> rows;

    private CsvTable(String name, Path filePath, List<String> headers, List<List<String>> rows) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.filePath = Objects.requireNonNull(filePath, "filePath must not be null");
        this.headers = List.copyOf(headers);
        this.rows = new ArrayList<>(rows.size());
        for (List<String> row : rows) {
            Map<String, String> record = listToMap(row);
            this.rows.add(record);
        }
    }

    public static CsvTable open(String name) throws IOException {
        return open(name, DEFAULT_DIRECTORY);
    }

    public static CsvTable open(String name, Path directory) throws IOException {
        Objects.requireNonNull(directory, "directory must not be null");
        Path filePath = resolveFilePath(name, directory);

        if (Files.notExists(filePath)) {
            throw new NoSuchFileException(
                    filePath.toString(),
                    null,
                    "Table '%s' does not exist.".formatted(filePath.toAbsolutePath())
            );
        }

        List<List<String>> parsed = readCsv(filePath);
        if (parsed.isEmpty()) {
            throw new IOException("Table file is empty: " + filePath.toAbsolutePath());
        }

        List<String> headers = parsed.getFirst();
        List<List<String>> rows = parsed.subList(1, parsed.size());
        return new CsvTable(name, filePath, headers, rows);
    }

    public static CsvTable create(String name, List<String> headers) throws IOException {
        return create(name, DEFAULT_DIRECTORY, headers);
    }

    public static CsvTable create(String name, Path directory, List<String> headers) throws IOException {
        Objects.requireNonNull(directory, "directory must not be null");
        Objects.requireNonNull(headers, "headers must not be null");
        if (headers.isEmpty()) {
            throw new IllegalArgumentException("headers must not be empty");
        }

        Path filePath = resolveFilePath(name, directory);
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        String headerLine = formatCsvLine(headers) + System.lineSeparator();
        Files.writeString(filePath, headerLine, StandardCharsets.UTF_8);

        return new CsvTable(name, filePath, headers, List.of());
    }

    public void save() throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        List<String> lines = new ArrayList<>(rows.size() + 1);
        lines.add(formatCsvLine(headers));
        for (Map<String, String> row : rows) {
            lines.add(formatCsvLine(mapToList(row)));
        }

        Files.write(filePath, lines, StandardCharsets.UTF_8);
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

    public List<Map<String, String>> getRows() {
        List<Map<String, String>> copy = new ArrayList<>(rows.size());
        for (Map<String, String> row : rows) {
            copy.add(Map.copyOf(row));
        }
        return copy;
    }

    @Override
    public String toString() {
        return AsciiTableFormatter.format(headers, rows);
    }

    private Map<String, String> listToMap(List<String> row) {
        Map<String, String> map = new HashMap<>();

        for (int col = 0; col < headers.size(); col++) {
            String key = headers.get(col);
            String value = row.get(col);
            map.put(key, value);
        }

        return map;
    }

    private List<String> mapToList(Map<String, String> row) {
        List<String> list = new ArrayList<>(row.size());

        for (String key : headers) {
            String value = row.get(key);
            list.add(value);
        }

        return list;
    }

    private static Path resolveFilePath(String name, Path directory) {
        Objects.requireNonNull(name, "name must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        String fileName = name.endsWith(".csv") ? name : name + ".csv";
        return directory.resolve(fileName);
    }

    private static List<List<String>> readCsv(Path filePath) throws IOException {
        List<List<String>> records = new ArrayList<>();
        for (String line : Files.readAllLines(filePath, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            records.add(parseCsvLine(line));
        }
        return records;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();

        for (String value : line.split(",")) {
            values.add(value.trim());
        }
        return values;
    }

    private static String formatCsvLine(List<String> fields) {
        return String.join(",", fields);
    }

    private static List<List<String>> copyRows(List<List<String>> source) {
        if (source == null || source.isEmpty()) {
            return List.of();
        }
        List<List<String>> copy = new ArrayList<>(source.size());
        for (List<String> row : source) {
            copy.add(List.copyOf(row));
        }
        return copy;
    }
}