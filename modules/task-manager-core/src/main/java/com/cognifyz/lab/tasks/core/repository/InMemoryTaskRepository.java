package com.cognifyz.lab.tasks.core.repository;

import com.cognifyz.lab.tasks.core.model.Priority;
import com.cognifyz.lab.tasks.core.model.Task;
import com.cognifyz.lab.tasks.core.model.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * {@link ArrayList}-backed in-memory task repository with monotonically increasing IDs.
 * Deleted IDs are never reused.
 */
public class InMemoryTaskRepository implements TaskRepository {
    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    @Override
    public Task add(
            String title,
            String description,
            Priority priority,
            TaskStatus status,
            LocalDate dueDate,
            LocalDateTime createdAt
    ) {
        Task task = new Task(nextId, title, description, priority, status, dueDate, createdAt, createdAt);
        nextId++;
        tasks.add(task);
        return task.copy();
    }

    @Override
    public List<Task> findAll() {
        List<Task> snapshot = new ArrayList<>(tasks.size());
        for (Task task : tasks) {
            snapshot.add(task.copy());
        }
        return snapshot;
    }

    @Override
    public Optional<Task> findById(int id) {
        for (Task task : tasks) {
            if (task.getId() == id) {
                return Optional.of(task.copy());
            }
        }
        return Optional.empty();
    }

    @Override
    public Task update(Task updatedTask) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == updatedTask.getId()) {
                Task copy = updatedTask.copy();
                tasks.set(i, copy);
                return copy.copy();
            }
        }
        throw new NoSuchElementException("No task found with ID " + updatedTask.getId() + ".");
    }

    @Override
    public boolean deleteById(int id) {
        return tasks.removeIf(task -> task.getId() == id);
    }

    @Override
    public int count() {
        return tasks.size();
    }

    @Override
    public int getNextId() {
        return nextId;
    }
}
