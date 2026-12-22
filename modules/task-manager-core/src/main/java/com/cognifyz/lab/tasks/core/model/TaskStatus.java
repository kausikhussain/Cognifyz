package com.cognifyz.lab.tasks.core.model;

import java.util.Locale;

/**
 * Lifecycle completion status for a task.
 */
public enum TaskStatus {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Parses a user-supplied status token (menu digit 1-3 or label alias).
     */
    public static TaskStatus parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
        return switch (normalized) {
            case "1", "PENDING", "OPEN", "BACKLOG" -> PENDING;
            case "2", "IN_PROGRESS", "INPROGRESS", "ACTIVE" -> IN_PROGRESS;
            case "3", "COMPLETED", "DONE" -> COMPLETED;
            default -> null;
        };
    }
}
