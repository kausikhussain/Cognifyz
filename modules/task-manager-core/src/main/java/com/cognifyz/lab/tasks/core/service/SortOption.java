package com.cognifyz.lab.tasks.core.service;

/**
 * Supported sort orders for displaying tasks.
 */
public enum SortOption {
    ID_ASC("ID (ascending)"),
    CREATED_ASC("Created time (oldest first)"),
    UPDATED_DESC("Last updated (newest first)"),
    DUE_DATE_ASC("Due date (soonest first)"),
    PRIORITY_DESC("Priority (highest first)");

    private final String label;

    SortOption(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
