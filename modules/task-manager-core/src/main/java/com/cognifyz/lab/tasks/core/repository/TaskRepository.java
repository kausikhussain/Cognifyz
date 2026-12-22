package com.cognifyz.lab.tasks.core.repository;

import com.cognifyz.lab.tasks.core.model.Priority;
import com.cognifyz.lab.tasks.core.model.Task;
import com.cognifyz.lab.tasks.core.model.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Shared repository abstraction implemented by both {@link InMemoryTaskRepository} (Task 03)
 * and JSON file persistence (Task 05).
 */
public interface TaskRepository {
    Task add(
            String title,
            String description,
            Priority priority,
            TaskStatus status,
            LocalDate dueDate,
            LocalDateTime createdAt
    );

    List<Task> findAll();

    Optional<Task> findById(int id);

    Task update(Task updatedTask);

    boolean deleteById(int id);

    int count();

    int getNextId();
}
