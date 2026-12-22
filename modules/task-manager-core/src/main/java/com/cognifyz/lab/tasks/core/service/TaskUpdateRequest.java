package com.cognifyz.lab.tasks.core.service;

import com.cognifyz.lab.tasks.core.model.Priority;
import com.cognifyz.lab.tasks.core.model.TaskStatus;

import java.time.LocalDate;

/**
 * Partial update payload; {@code null} preserves the existing value and explicit flags clear optional fields.
 */
public record TaskUpdateRequest(
        String title,
        String description,
        boolean clearDescription,
        Priority priority,
        TaskStatus status,
        LocalDate dueDate,
        boolean clearDueDate
) {
    public static TaskUpdateRequest none() {
        return new TaskUpdateRequest(null, null, false, null, null, null, false);
    }
}
