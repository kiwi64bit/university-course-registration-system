package repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class AsciiTableFormatter {
    private AsciiTableFormatter() {
    }

    static String format(List<String> headers, List<Map<String, String>> rows) {
        Objects.requireNonNull(headers, "headers must not be null");
        Objects.requireNonNull(rows, "rows must not be null");

        int columnCount = headers.size();
        int[] widths = new int[columnCount];

        for (int col = 0; col < columnCount; col++) {
            String header = Objects.toString(headers.get(col), "");
            widths[col] = header.length();
        }

        List<List<String>> matrix = new ArrayList<>(rows.size());
        for (Map<String, String> row : rows) {
            List<String> rowCells = new ArrayList<>(columnCount);
            for (int col = 0; col < columnCount; col++) {
                String key = headers.get(col);
                String cell = row.getOrDefault(key, "");
                rowCells.add(cell);
                widths[col] = Math.max(widths[col], cell.length());
            }
            matrix.add(rowCells);
        }

        String border = buildBorder(widths);
        StringBuilder out = new StringBuilder();
        out.append(border).append(System.lineSeparator());
        out.append(formatRow(headers, widths)).append(System.lineSeparator());
        out.append(border);

        for (List<String> row : matrix) {
            out.append(System.lineSeparator()).append(formatRow(row, widths));
        }
        out.append(System.lineSeparator()).append(border);
        return out.toString();
    }

    private static String buildBorder(int[] widths) {
        StringBuilder line = new StringBuilder("+");
        for (int width : widths) {
            line.repeat("-", width + 2).append("+");
        }
        return line.toString();
    }

    private static String formatRow(List<String> row, int[] widths) {
        StringBuilder line = new StringBuilder("|");
        for (int col = 0; col < widths.length; col++) {
            String cell = row.get(col);
            String cellFormat = "%-" + widths[col] + "s";
            line.append(" ").append(String.format(cellFormat, cell)).append(" |");
        }
        return line.toString();
    }
}
