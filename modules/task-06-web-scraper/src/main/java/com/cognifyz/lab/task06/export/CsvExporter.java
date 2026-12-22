package com.cognifyz.lab.task06.export;

import com.cognifyz.lab.task06.model.ScrapeTable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * RFC 4180 CSV exporter with spreadsheet formula-injection neutralization.
 */
public final class CsvExporter {
    private CsvExporter() {
    }

    public static String toCsv(ScrapeTable table) {
        Objects.requireNonNull(table, "table must not be null");
        StringBuilder sb = new StringBuilder();
        appendRow(sb, table.headers());
        for (List<String> row : table.rows()) {
            appendRow(sb, row);
        }
        return sb.toString();
    }

    public static Path export(ScrapeTable table, Path outputPath) throws IOException {
        Objects.requireNonNull(outputPath, "outputPath must not be null");
        Path absolute = outputPath.toAbsolutePath().normalize();
        if (absolute.getParent() != null) {
            Files.createDirectories(absolute.getParent());
        }
        Files.writeString(absolute, toCsv(table), StandardCharsets.UTF_8);
        return absolute;
    }

    public static String escapeCell(String raw) {
        String safe = neutralizeFormula(raw == null ? "" : raw);
        boolean needsQuoting = safe.indexOf(',') >= 0
                || safe.indexOf('"') >= 0
                || safe.indexOf('\n') >= 0
                || safe.indexOf('\r') >= 0;
        if (!needsQuoting) {
            return safe;
        }
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }

    static String neutralizeFormula(String value) {
        if (value.isEmpty()) {
            return value;
        }
        char first = value.charAt(0);
        if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t' || first == '\r') {
            return "'" + value;
        }
        return value;
    }

    private static void appendRow(StringBuilder sb, List<String> cells) {
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeCell(cells.get(i)));
        }
        sb.append("\r\n");
    }
}
