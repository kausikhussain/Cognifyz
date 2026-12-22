package com.cognifyz.lab.tasks.core.model;

import java.util.Locale;

/**
 * Priority levels for tasks, ordered from lowest to highest urgency.
 */
public enum Priority {
    LOW(1, "Low"),
    MEDIUM(2, "Medium"),
    HIGH(3, "High");

    private final int rank;
    private final String label;

    Priority(int rank, String label) {
        this.rank = rank;
        this.label = label;
    }

    public int getRank() {
        return rank;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Parses a user-supplied priority token (menu digit 1-3 or name).
     */
    public static Priority parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return switch (raw.trim().toUpperCase(Locale.ROOT)) {
            case "1", "L", "LOW" -> LOW;
            case "2", "M", "MED", "MEDIUM" -> MEDIUM;
            case "3", "H", "HIGH" -> HIGH;
            default -> null;
        };
    }
}
