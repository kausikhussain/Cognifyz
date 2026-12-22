package com.cognifyz.lab.tasks.core.service;

import com.cognifyz.lab.tasks.core.model.Priority;
import com.cognifyz.lab.tasks.core.model.Task;
import com.cognifyz.lab.tasks.core.model.TaskStatus;
import com.cognifyz.lab.tasks.core.model.TaskValidationException;
import com.cognifyz.lab.tasks.core.repository.TaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

/**
 * Shared business logic layer working identically with both {@code InMemoryTaskRepository}
 * and {@code JsonFileTaskRepository}.
 */
public class TaskService {
    private final TaskRepository repository;
    private final Clock clock;

    public TaskService(TaskRepository repository) {
        this(repository, Clock.systemDefaultZone());
    }

    public TaskService(TaskRepository repository, Clock clock) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Task createTask(String title, String description, Priority priority, LocalDate dueDate) {
        if (title == null || title.isBlank()) {
            throw new TaskValidationException("Task title cannot be blank.");
        }
        Priority effectivePriority = (priority == null) ? Priority.MEDIUM : priority;
        LocalDateTime now = LocalDateTime.now(clock);
        return repository.add(title.trim(), description, effectivePriority, TaskStatus.PENDING, dueDate, now);
    }

    public List<Task> listTasks(SortOption sortOption) {
        SortOption effective = (sortOption == null) ? SortOption.ID_ASC : sortOption;
        return repository.findAll().stream()
                .sorted(comparatorFor(effective))
                .toList();
    }

    public Optional<Task> getTaskById(int id) {
        if (id <= 0) {
            return Optional.empty();
        }
        return repository.findById(id);
    }

    public Task updateTask(int id, TaskUpdateRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        Task existing = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No task found with ID " + id + "."));

        if (request.title() != null) {
            existing.setTitle(request.title());
        }
        if (request.clearDescription()) {
            existing.setDescription("");
        } else if (request.description() != null) {
            existing.setDescription(request.description());
        }
        if (request.priority() != null) {
            existing.setPriority(request.priority());
        }
        if (request.status() != null) {
            existing.setStatus(request.status());
        }
        if (request.clearDueDate()) {
            existing.setDueDate(null);
        } else if (request.dueDate() != null) {
            existing.setDueDate(request.dueDate());
        }

        existing.setUpdatedAt(LocalDateTime.now(clock));
        return repository.update(existing);
    }

    public boolean deleteTask(int id) {
        if (id <= 0) {
            return false;
        }
        return repository.deleteById(id);
    }

    public List<Task> searchByTitle(String keyword, SortOption sortOption) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        String needle = keyword.trim().toLowerCase(Locale.ROOT);
        SortOption effective = (sortOption == null) ? SortOption.ID_ASC : sortOption;
        return repository.findAll().stream()
                .filter(task -> task.getTitle().toLowerCase(Locale.ROOT).contains(needle))
                .sorted(comparatorFor(effective))
                .toList();
    }

    public List<Task> filterByStatus(TaskStatus status, SortOption sortOption) {
        Objects.requireNonNull(status, "status must not be null");
        SortOption effective = (sortOption == null) ? SortOption.ID_ASC : sortOption;
        return repository.findAll().stream()
                .filter(task -> task.getStatus() == status)
                .sorted(comparatorFor(effective))
                .toList();
    }

    public int count() {
        return repository.count();
    }

    private Comparator<Task> comparatorFor(SortOption option) {
        return switch (option) {
            case ID_ASC -> Comparator.comparingInt(Task::getId);
            case CREATED_ASC -> Comparator.comparing(Task::getCreatedAt).thenComparingInt(Task::getId);
            case UPDATED_DESC -> Comparator.comparing(Task::getUpdatedAt).reversed()
                    .thenComparingInt(Task::getId);
            case DUE_DATE_ASC -> Comparator.comparing(
                    Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparingInt(Task::getId);
            case PRIORITY_DESC -> Comparator.comparingInt((Task t) -> t.getPriority().getRank()).reversed()
                    .thenComparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparingInt(Task::getId);
        };
    }
}
