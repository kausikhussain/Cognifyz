package com.cognifyz.lab.task06.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Uniform tabular dataset returned by all scraper modes for display, search, sorting, and export.
 */
public record ScrapeTable(
        List<String> headers,
        List<List<String>> rows
) {
    public ScrapeTable {
        Objects.requireNonNull(headers, "headers must not be null");
        Objects.requireNonNull(rows, "rows must not be null");
        headers = List.copyOf(headers);
        List<List<String>> copiedRows = new ArrayList<>(rows.size());
        for (List<String> row : rows) {
            copiedRows.add(List.copyOf(row));
        }
        rows = List.copyOf(copiedRows);
    }

    public boolean isEmpty() {
        return rows.isEmpty();
    }

    public int rowCount() {
        return rows.size();
    }

    /**
     * Filters rows containing the keyword (case-insensitive) in any cell.
     */
    public ScrapeTable filterByKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return this;
        }
        String needle = keyword.trim().toLowerCase(Locale.ROOT);
        List<List<String>> matched = new ArrayList<>();
        for (List<String> row : rows) {
            boolean found = false;
            for (String cell : row) {
                if (cell != null && cell.toLowerCase(Locale.ROOT).contains(needle)) {
                    found = true;
                    break;
                }
            }
            if (found) {
                matched.add(row);
            }
        }
        return new ScrapeTable(headers, matched);
    }

    /**
     * Returns a copy sorted by the given 0-based column index.
     * Attempts numeric comparison first (stripping currency symbols like {@code £} or {@code $})
     * so prices and ratings sort numerically rather than lexicographically.
     */
    public ScrapeTable sortByColumn(int columnIndex, boolean ascending) {
        if (columnIndex < 0 || columnIndex >= headers.size()) {
            throw new IllegalArgumentException("Column index out of bounds: " + columnIndex);
        }
        Comparator<List<String>> comparator = (a, b) -> {
            String left = cellAt(a, columnIndex);
            String right = cellAt(b, columnIndex);
            Double numLeft = tryParseNumber(left);
            Double numRight = tryParseNumber(right);
            int cmp;
            if (numLeft != null && numRight != null) {
                cmp = Double.compare(numLeft, numRight);
            } else {
                cmp = left.compareToIgnoreCase(right);
            }
            return ascending ? cmp : -cmp;
        };
        List<List<String>> sorted = new ArrayList<>(rows);
        sorted.sort(comparator);
        return new ScrapeTable(headers, sorted);
    }

    private static String cellAt(List<String> row, int index) {
        if (index >= row.size() || row.get(index) == null) {
            return "";
        }
        return row.get(index);
    }

    private static Double tryParseNumber(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String cleaned = raw.trim()
                .replace("£", "")
                .replace("$", "")
                .replace("€", "")
                .replace(",", "");
        try {
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
