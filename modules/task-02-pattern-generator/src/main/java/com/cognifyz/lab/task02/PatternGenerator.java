package com.cognifyz.lab.task02;

import java.util.Objects;

/**
 * Pure loop-based generators for all supported number patterns.
 * Each method returns a formatted {@link String} using {@code '\n'} line endings
 * and no trailing spaces so exact output can be verified in unit tests.
 */
public final class PatternGenerator {
    private PatternGenerator() {
    }

    /**
     * Dispatches to the selected pattern generator after validating the row bound.
     */
    public static String generate(PatternType type, int rows) {
        Objects.requireNonNull(type, "type must not be null");
        validateRows(type, rows);
        return switch (type) {
            case INCREASING_TRIANGLE -> increasingTriangle(rows);
            case NUMBER_PYRAMID -> numberPyramid(rows);
            case INVERTED_PYRAMID -> invertedPyramid(rows);
            case PALINDROMIC_PYRAMID -> palindromicPyramid(rows);
            case NUMBER_DIAMOND -> numberDiamond(rows);
            case FLOYDS_TRIANGLE -> floydsTriangle(rows);
            case PASCALS_TRIANGLE -> pascalsTriangle(rows);
        };
    }

    /**
     * Left-aligned increasing triangle (rows 1..r).
     */
    public static String increasingTriangle(int rows) {
        validateRows(PatternType.INCREASING_TRIANGLE, rows);
        int cellWidth = digitWidth(rows);
        StringBuilder sb = new StringBuilder();
        for (int r = 1; r <= rows; r++) {
            for (int c = 1; c <= r; c++) {
                if (c > 1) {
                    sb.append(' ');
                }
                sb.append(formatInt(c, cellWidth));
            }
            appendNewlineIfNeeded(sb, r, rows);
        }
        return sb.toString();
    }

    /**
     * Centered pyramid repeating the row index on each line.
     */
    public static String numberPyramid(int rows) {
        validateRows(PatternType.NUMBER_PYRAMID, rows);
        int cellWidth = digitWidth(rows);
        int gap = symmetricGap(cellWidth);
        int halfStride = (cellWidth + gap) / 2;
        StringBuilder sb = new StringBuilder();
        for (int r = 1; r <= rows; r++) {
            sb.append(" ".repeat((rows - r) * halfStride));
            for (int c = 1; c <= r; c++) {
                if (c > 1) {
                    sb.append(" ".repeat(gap));
                }
                sb.append(formatInt(r, cellWidth));
            }
            appendNewlineIfNeeded(sb, r, rows);
        }
        return sb.toString();
    }

    /**
     * Centered inverted pyramid shrinking from n numbers down to 1.
     */
    public static String invertedPyramid(int rows) {
        validateRows(PatternType.INVERTED_PYRAMID, rows);
        int cellWidth = digitWidth(rows);
        int gap = symmetricGap(cellWidth);
        int halfStride = (cellWidth + gap) / 2;
        StringBuilder sb = new StringBuilder();
        for (int r = rows; r >= 1; r--) {
            sb.append(" ".repeat((rows - r) * halfStride));
            for (int c = 1; c <= r; c++) {
                if (c > 1) {
                    sb.append(" ".repeat(gap));
                }
                sb.append(formatInt(c, cellWidth));
            }
            if (r > 1) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    /**
     * Centered palindromic pyramid: 1, 1 2 1, 1 2 3 2 1, ...
     */
    public static String palindromicPyramid(int rows) {
        validateRows(PatternType.PALINDROMIC_PYRAMID, rows);
        StringBuilder sb = new StringBuilder();
        for (int r = 1; r <= rows; r++) {
            appendPalindromeRow(sb, r, rows);
            appendNewlineIfNeeded(sb, r, rows);
        }
        return sb.toString();
    }

    /**
     * Symmetric palindromic number diamond of half-height {@code rows} (total lines = 2*rows - 1).
     */
    public static String numberDiamond(int rows) {
        validateRows(PatternType.NUMBER_DIAMOND, rows);
        StringBuilder sb = new StringBuilder();
        for (int r = 1; r <= rows; r++) {
            appendPalindromeRow(sb, r, rows);
            if (rows > 1 || r < rows) {
                sb.append('\n');
            }
        }
        for (int r = rows - 1; r >= 1; r--) {
            appendPalindromeRow(sb, r, rows);
            if (r > 1) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    /**
     * Floyd's triangle containing consecutive integers starting at 1.
     */
    public static String floydsTriangle(int rows) {
        validateRows(PatternType.FLOYDS_TRIANGLE, rows);
        int maxValue = rows * (rows + 1) / 2;
        int cellWidth = digitWidth(maxValue);
        int nextNumber = 1;
        StringBuilder sb = new StringBuilder();
        for (int r = 1; r <= rows; r++) {
            for (int c = 1; c <= r; c++) {
                if (c > 1) {
                    sb.append(' ');
                }
                sb.append(formatInt(nextNumber++, cellWidth));
            }
            appendNewlineIfNeeded(sb, r, rows);
        }
        return sb.toString();
    }

    /**
     * Centered Pascal's triangle computed iteratively with {@code long} arithmetic.
     */
    public static String pascalsTriangle(int rows) {
        validateRows(PatternType.PASCALS_TRIANGLE, rows);
        long[][] triangle = new long[rows][];
        long maxValue = 1L;
        for (int r = 0; r < rows; r++) {
            triangle[r] = new long[r + 1];
            triangle[r][0] = 1L;
            triangle[r][r] = 1L;
            for (int c = 1; c < r; c++) {
                triangle[r][c] = triangle[r - 1][c - 1] + triangle[r - 1][c];
                if (triangle[r][c] > maxValue) {
                    maxValue = triangle[r][c];
                }
            }
        }

        int cellWidth = Long.toString(maxValue).length();
        int gap = symmetricGap(cellWidth);
        int halfStride = (cellWidth + gap) / 2;
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            sb.append(" ".repeat((rows - 1 - r) * halfStride));
            for (int c = 0; c <= r; c++) {
                if (c > 0) {
                    sb.append(" ".repeat(gap));
                }
                sb.append(formatLong(triangle[r][c], cellWidth));
            }
            appendNewlineIfNeeded(sb, r + 1, rows);
        }
        return sb.toString();
    }

    private static void appendPalindromeRow(StringBuilder sb, int row, int maxRows) {
        sb.append("  ".repeat(maxRows - row));
        for (int asc = 1; asc <= row; asc++) {
            if (asc > 1) {
                sb.append(' ');
            }
            sb.append(asc);
        }
        for (int desc = row - 1; desc >= 1; desc--) {
            sb.append(' ').append(desc);
        }
    }

    private static void validateRows(PatternType type, int rows) {
        if (rows < type.getMinRows() || rows > type.getMaxRows()) {
            throw new IllegalArgumentException(
                    type.getDisplayName() + " requires rows between "
                            + type.getMinRows() + " and " + type.getMaxRows() + " (got " + rows + ").");
        }
    }

    /**
     * Ensures cellWidth + gap is even so integer half-stride centers every row symmetrically.
     */
    private static int symmetricGap(int cellWidth) {
        return (cellWidth % 2 == 1) ? 1 : 2;
    }

    private static int digitWidth(int value) {
        return Integer.toString(value).length();
    }

    private static String formatInt(int value, int width) {
        return formatLong(value, width);
    }

    private static String formatLong(long value, int width) {
        String text = Long.toString(value);
        if (text.length() >= width) {
            return text;
        }
        return " ".repeat(width - text.length()) + text;
    }

    private static void appendNewlineIfNeeded(StringBuilder sb, int currentRow, int totalRows) {
        if (currentRow < totalRows) {
            sb.append('\n');
        }
    }
}
