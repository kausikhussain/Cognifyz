package com.cognifyz.lab.tasks.core.model;

/**
 * Thrown when a task violates domain validation invariants.
 */
public class TaskValidationException extends IllegalArgumentException {
    public TaskValidationException(String message) {
        super(message);
    }
}
