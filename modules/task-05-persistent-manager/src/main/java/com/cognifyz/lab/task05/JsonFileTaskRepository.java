package com.cognifyz.lab.task05;

import com.cognifyz.lab.tasks.core.model.Priority;
import com.cognifyz.lab.tasks.core.model.Task;
import com.cognifyz.lab.tasks.core.model.TaskStatus;
import com.cognifyz.lab.tasks.core.model.TaskValidationException;
import com.cognifyz.lab.tasks.core.repository.TaskRepository;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Jackson-backed JSON {@link TaskRepository} implementing safe atomic temp-file writes,
 * record validation, rollback on failed save, and automatic backup of malformed/corrupt files.
 */
public class JsonFileTaskRepository implements TaskRepository {
    public static final int SCHEMA_VERSION = 1;
    private static final DateTimeFormatter BACKUP_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private final Path storagePath;
    private final ObjectMapper objectMapper;
    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;
    private boolean writeProtected;
    private StorageLoadReport lastLoadReport = new StorageLoadReport(0, 0, false, null, List.of());

    public JsonFileTaskRepository(Path storagePath) {
        this.storagePath = Objects.requireNonNull(storagePath, "storagePath must not be null")
                .toAbsolutePath()
                .normalize();
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .enable(SerializationFeature.INDENT_OUTPUT)
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(JsonGenerator.Feature.AUTO_CLOSE_TARGET);
    }

    public Path getStoragePath() {
        return storagePath;
    }

    public StorageLoadReport getLastLoadReport() {
        return lastLoadReport;
    }

    public boolean isWriteProtected() {
        return writeProtected;
    }

    /**
     * Loads and validates existing records from disk without overwriting malformed files.
     */
    public StorageLoadReport load() {
        tasks.clear();
        nextId = 1;
        writeProtected = false;

        if (!Files.exists(storagePath)) {
            lastLoadReport = new StorageLoadReport(0, 0, false, null, List.of());
            return lastLoadReport;
        }
        if (Files.isDirectory(storagePath)) {
            writeProtected = true;
            throw new StorageException("Storage path points to a directory, not a file: " + storagePath);
        }

        String rawJson;
        try {
            rawJson = Files.readString(storagePath, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            writeProtected = true;
            throw new StorageException("Failed to read tasks file '" + storagePath + "': " + ex.getMessage(), ex);
        }

        if (rawJson.isBlank()) {
            lastLoadReport = new StorageLoadReport(0, 0, false, null, List.of());
            return lastLoadReport;
        }

        TaskStorePayload payload;
        try {
            payload = objectMapper.readValue(rawJson, TaskStorePayload.class);
        } catch (JacksonException ex) {
            Path backup = createBackup();
            writeProtected = true;
            List<String> warnings = List.of(
                    "Malformed JSON detected in " + storagePath + ": " + ex.getOriginalMessage(),
                    "Untouched original backed up to: " + backup,
                    "Writes are disabled for this session so corrupted data is never silently overwritten."
            );
            lastLoadReport = new StorageLoadReport(0, 0, true, backup, warnings);
            return lastLoadReport;
        }

        if (payload == null) {
            Path backup = createBackup();
            writeProtected = true;
            List<String> warnings = List.of(
                    "Tasks file contained JSON null; backed up to: " + backup,
                    "Writes are disabled until the file is inspected or replaced."
            );
            lastLoadReport = new StorageLoadReport(0, 0, true, backup, warnings);
            return lastLoadReport;
        }

        List<String> warnings = new ArrayList<>();
        Set<Integer> seenIds = new HashSet<>();
        int maxId = 0;
        int skipped = 0;

        List<TaskRecordDto> rawRecords = (payload.tasks() == null) ? List.of() : payload.tasks();
        for (int i = 0; i < rawRecords.size(); i++) {
            TaskRecordDto dto = rawRecords.get(i);
            try {
                Task validated = validateAndConvert(dto);
                if (!seenIds.add(validated.getId())) {
                    throw new TaskValidationException("Duplicate task ID " + validated.getId());
                }
                tasks.add(validated);
                if (validated.getId() > maxId) {
                    maxId = validated.getId();
                }
            } catch (RuntimeException ex) {
                skipped++;
                warnings.add("Record #" + (i + 1) + " skipped (invalid): " + ex.getMessage());
            }
        }

        Path backup = null;
        if (skipped > 0) {
            backup = createBackup();
            warnings.add("Original file containing invalid record(s) backed up to: " + backup);
        }

        nextId = Math.max(Math.max(1, payload.nextId()), maxId + 1);
        lastLoadReport = new StorageLoadReport(tasks.size(), skipped, false, backup, warnings);
        return lastLoadReport;
    }

    @Override
    public Task add(
            String title,
            String description,
            Priority priority,
            TaskStatus status,
            LocalDate dueDate,
            LocalDateTime createdAt
    ) {
        ensureWritable();
        List<Task> snapshot = snapshot();
        int prevNextId = nextId;

        Task created = new Task(nextId, title, description, priority, status, dueDate, createdAt, createdAt);
        nextId++;
        tasks.add(created);
        persistOrRollback(snapshot, prevNextId);
        return created.copy();
    }

    @Override
    public List<Task> findAll() {
        return snapshot();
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
        ensureWritable();
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == updatedTask.getId()) {
                List<Task> snapshot = snapshot();
                int prevNextId = nextId;
                Task copy = updatedTask.copy();
                tasks.set(i, copy);
                persistOrRollback(snapshot, prevNextId);
                return copy.copy();
            }
        }
        throw new NoSuchElementException("No task found with ID " + updatedTask.getId() + ".");
    }

    @Override
    public boolean deleteById(int id) {
        ensureWritable();
        List<Task> snapshot = snapshot();
        int prevNextId = nextId;
        boolean removed = tasks.removeIf(task -> task.getId() == id);
        if (removed) {
            persistOrRollback(snapshot, prevNextId);
        }
        return removed;
    }

    @Override
    public int count() {
        return tasks.size();
    }

    @Override
    public int getNextId() {
        return nextId;
    }

    private void ensureWritable() {
        if (writeProtected) {
            throw new StorageException(
                    "Storage is write-protected due to a previous load/corruption error. Inspect: " + storagePath);
        }
    }

    private List<Task> snapshot() {
        List<Task> copy = new ArrayList<>(tasks.size());
        for (Task task : tasks) {
            copy.add(task.copy());
        }
        return copy;
    }

    private void persistOrRollback(List<Task> snapshot, int prevNextId) {
        try {
            saveAtomically();
        } catch (StorageException ex) {
            tasks.clear();
            tasks.addAll(snapshot);
            nextId = prevNextId;
            throw ex;
        }
    }

    private void saveAtomically() {
        Path parent = storagePath.getParent();
        if (parent == null) {
            throw new StorageException("Storage path has no parent directory: " + storagePath);
        }
        if (Files.exists(storagePath) && Files.isDirectory(storagePath)) {
            throw new StorageException("Cannot save: target path is a directory: " + storagePath);
        }

        List<TaskRecordDto> dtoList = new ArrayList<>(tasks.size());
        for (Task t : tasks) {
            dtoList.add(new TaskRecordDto(
                    t.getId(),
                    t.getTitle(),
                    t.getDescription(),
                    t.getPriority(),
                    t.getStatus(),
                    t.getDueDate(),
                    t.getCreatedAt(),
                    t.getUpdatedAt()
            ));
        }
        TaskStorePayload payload = new TaskStorePayload(SCHEMA_VERSION, nextId, dtoList);

        Path tempFile = null;
        try {
            Files.createDirectories(parent);
            tempFile = Files.createTempFile(parent, "tasks-", ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                objectMapper.writeValue(writer, payload);
                writer.flush();
            }
            try {
                Files.move(tempFile, storagePath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tempFile, storagePath, StandardCopyOption.REPLACE_EXISTING);
            }
            tempFile = null;
        } catch (IOException ex) {
            throw new StorageException("Failed to save JSON to '" + storagePath + "': " + ex.getMessage(), ex);
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {
                    // Best-effort cleanup of temp file.
                }
            }
        }
    }

    private Task validateAndConvert(TaskRecordDto dto) {
        if (dto == null) {
            throw new TaskValidationException("Task record is null.");
        }
        if (dto.id() == null || dto.id() <= 0) {
            throw new TaskValidationException("Task ID must be positive.");
        }
        if (dto.priority() == null) {
            throw new TaskValidationException("Task priority is missing.");
        }
        if (dto.status() == null) {
            throw new TaskValidationException("Task status is missing.");
        }
        if (dto.createdAt() == null) {
            throw new TaskValidationException("Task createdAt timestamp is missing.");
        }
        LocalDateTime updated = (dto.updatedAt() == null) ? dto.createdAt() : dto.updatedAt();
        return new Task(dto.id(), dto.title(), dto.description(), dto.priority(),
                dto.status(), dto.dueDate(), dto.createdAt(), updated);
    }

    private Path createBackup() {
        String baseName = storagePath.getFileName().toString();
        String stamp = LocalDateTime.now().format(BACKUP_TIMESTAMP);
        Path parent = storagePath.getParent();
        Path backup = parent.resolve(baseName + ".corrupt." + stamp + ".bak");
        int counter = 1;
        while (Files.exists(backup)) {
            backup = parent.resolve(baseName + ".corrupt." + stamp + "-" + counter + ".bak");
            counter++;
        }
        try {
            Files.copy(storagePath, backup);
            return backup;
        } catch (IOException ex) {
            throw new StorageException("Corrupted JSON detected and backup creation failed at '"
                    + backup + "': " + ex.getMessage(), ex);
        }
    }
}
