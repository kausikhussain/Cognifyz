package com.cognifyz.lab.tasks.core.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Shared domain entity used by both Task 03 (in-memory) and Task 05 (JSON-persisted).
 */
public class Task {
    public static final int MAX_TITLE_LENGTH = 120;
    public static final int MAX_DESCRIPTION_LENGTH = 1000;

    private final int id;
    private String title;
    private String description;
    private Priority priority;
    private TaskStatus status;
    private LocalDate dueDate;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Task(
            int id,
            String title,
            String description,
            Priority priority,
            TaskStatus status,
            LocalDate dueDate,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        if (id <= 0) {
            throw new TaskValidationException("Task ID must be a positive integer.");
        }
        this.id = id;
        setTitle(title);
        setDescription(description);
        this.priority = Objects.requireNonNull(priority, "Priority must not be null.");
        this.status = Objects.requireNonNull(status, "Status must not be null.");
        this.dueDate = dueDate;
        this.createdAt = Objects.requireNonNull(createdAt, "Created timestamp must not be null.");
        this.updatedAt = (updatedAt == null) ? createdAt : updatedAt;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new TaskValidationException("Task title cannot be blank.");
        }
        String trimmed = title.trim();
        if (trimmed.length() > MAX_TITLE_LENGTH) {
            throw new TaskValidationException("Task title cannot exceed " + MAX_TITLE_LENGTH + " characters.");
        }
        this.title = trimmed;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        String normalized = (description == null) ? "" : description;
        if (normalized.length() > MAX_DESCRIPTION_LENGTH) {
            throw new TaskValidationException(
                    "Task description cannot exceed " + MAX_DESCRIPTION_LENGTH + " characters.");
        }
        this.description = normalized;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = Objects.requireNonNull(priority, "Priority must not be null.");
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = Objects.requireNonNull(status, "Status must not be null.");
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = Objects.requireNonNull(updatedAt, "Updated timestamp must not be null.");
    }

    /**
     * Returns a defensive copy so external callers cannot mutate repository internals directly.
     */
    public Task copy() {
        return new Task(id, title, description, priority, status, dueDate, createdAt, updatedAt);
    }

    @Override
    public String toString() {
        return "Task{id=" + id + ", title='" + title + "', priority=" + priority
                + ", status=" + status + ", dueDate=" + dueDate + "}";
    }
}
