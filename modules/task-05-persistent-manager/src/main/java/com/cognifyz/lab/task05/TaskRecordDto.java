package com.cognifyz.lab.task05;

import com.cognifyz.lab.tasks.core.model.Priority;
import com.cognifyz.lab.tasks.core.model.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Jackson serialization DTO for a single task record.
 */
public record TaskRecordDto(
        Integer id,
        String title,
        String description,
        Priority priority,
        TaskStatus status,
        LocalDate dueDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
