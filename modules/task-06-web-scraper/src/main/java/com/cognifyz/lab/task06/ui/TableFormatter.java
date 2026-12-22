package com.cognifyz.lab.task06.ui;

import com.cognifyz.lab.task06.model.ScrapeTable;

import java.util.List;

/**
 * Formats {@link ScrapeTable} instances as clean, bounded-width ASCII tables.
 */
public final class TableFormatter {
    private static final int DEFAULT_MAX_COL_WIDTH = 44;

    private TableFormatter() {
    }

    public static String format(ScrapeTable table) {
        return format(table, DEFAULT_MAX_COL_WIDTH, 50);
    }

    /**
     * Renders up to {@code maxRows} rows into an aligned ASCII table.
     */
    public static String format(ScrapeTable table, int maxColWidth, int maxRows) {
        if (table.isEmpty()) {
            return "  (No rows to display.)";
        }
        List<String> headers = table.headers();
        List<List<String>> rows = table.rows();
        int colCount = headers.size();
        int displayRows = Math.min(rows.size(), maxRows);

        int[] widths = new int[colCount];
        for (int c = 0; c < colCount; c++) {
            widths[c] = Math.min(maxColWidth, sanitize(headers.get(c)).length());
        }
        for (int r = 0; r < displayRows; r++) {
            List<String> row = rows.get(r);
            for (int c = 0; c < colCount; c++) {
                String value = c < row.size() ? sanitize(row.get(c)) : "";
                widths[c] = Math.max(widths[c], Math.min(maxColWidth, value.length()));
            }
        }

        String border = buildBorder(widths);
        StringBuilder sb = new StringBuilder();
        sb.append(border).append(System.lineSeparator());
        sb.append(buildRow(headers, widths, maxColWidth)).append(System.lineSeparator());
        sb.append(border).append(System.lineSeparator());
        for (int r = 0; r < displayRows; r++) {
            sb.append(buildRow(rows.get(r), widths, maxColWidth)).append(System.lineSeparator());
        }
        sb.append(border);
        if (rows.size() > displayRows) {
            sb.append(System.lineSeparator())
                    .append("  ... showing ").append(displayRows).append(" of ").append(rows.size())
                    .append(" row(s). Export to CSV/JSON for the complete dataset.");
        }
        return sb.toString();
    }

    private static String buildBorder(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) {
            sb.append("-".repeat(w + 2)).append("+");
        }
        return sb.toString();
    }

    private static String buildRow(List<String> cells, int[] widths, int maxColWidth) {
        StringBuilder sb = new StringBuilder("|");
        for (int c = 0; c < widths.length; c++) {
            String raw = c < cells.size() ? sanitize(cells.get(c)) : "";
            String clipped = truncate(raw, maxColWidth);
            sb.append(' ').append(clipped).append(" ".repeat(widths[c] - clipped.length())).append(" |");
        }
        return sb.toString();
    }

    private static String sanitize(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\r", " ").replace("\n", " ").replace("\t", " ").trim();
    }

    private static String truncate(String value, int maxWidth) {
        if (value.length() <= maxWidth) {
            return value;
        }
        if (maxWidth <= 3) {
            return value.substring(0, maxWidth);
        }
        return value.substring(0, maxWidth - 3) + "...";
    }
}
