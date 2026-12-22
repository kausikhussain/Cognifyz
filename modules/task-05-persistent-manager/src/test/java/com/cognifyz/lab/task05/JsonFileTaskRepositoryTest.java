package com.cognifyz.lab.task05;

import com.cognifyz.lab.tasks.core.model.Priority;
import com.cognifyz.lab.tasks.core.model.Task;
import com.cognifyz.lab.tasks.core.model.TaskStatus;
import com.cognifyz.lab.tasks.core.service.SortOption;
import com.cognifyz.lab.tasks.core.service.TaskService;
import com.cognifyz.lab.tasks.core.service.TaskUpdateRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonFileTaskRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void missingAndEmptyFilesInitializeEmptyStoreAtIdOne() throws IOException {
        Path missing = tempDir.resolve("nested/tasks.json");
        JsonFileTaskRepository repo1 = new JsonFileTaskRepository(missing);
        StorageLoadReport r1 = repo1.load();
        assertEquals(0, r1.loadedCount());
        assertFalse(r1.corruptedFile());
        assertEquals(1, repo1.getNextId());

        Path empty = tempDir.resolve("empty.json");
        Files.writeString(empty, "   \n", StandardCharsets.UTF_8);
        JsonFileTaskRepository repo2 = new JsonFileTaskRepository(empty);
        assertEquals(0, repo2.load().loadedCount());
        assertEquals(1, repo2.getNextId());
    }

    @Test
    void savesLoadsUpdatesDeletesAndPersistsAcrossRestarts() throws IOException {
        Path file = tempDir.resolve("data/tasks.json");

        // Session 1
        JsonFileTaskRepository repo1 = new JsonFileTaskRepository(file);
        repo1.load();
        TaskService svc1 = new TaskService(repo1);
        Task t1 = svc1.createTask("Design | Schema", "Line 1\nLine 2 \"quoted\" café", Priority.HIGH,
                LocalDate.of(2026, 12, 29));
        Task t2 = svc1.createTask("Remove me", "Temp", Priority.LOW, null);
        assertEquals(1, t1.getId());
        assertEquals(2, t2.getId());
        assertTrue(Files.exists(file));

        // Session 2 (restart simulation)
        JsonFileTaskRepository repo2 = new JsonFileTaskRepository(file);
        StorageLoadReport loaded = repo2.load();
        assertEquals(2, loaded.loadedCount());
        assertEquals(0, loaded.skippedInvalidRecords());

        TaskService svc2 = new TaskService(repo2);
        svc2.updateTask(1, new TaskUpdateRequest("Design | Final", null, false, null, TaskStatus.COMPLETED, null, false));
        assertTrue(svc2.deleteTask(2));
        Task t3 = svc2.createTask("After Restart", "ID must be 3", Priority.MEDIUM, null);
        assertEquals(3, t3.getId());

        // Session 3 (verify update, delete, and monotonic nextId survived)
        JsonFileTaskRepository repo3 = new JsonFileTaskRepository(file);
        repo3.load();
        TaskService svc3 = new TaskService(repo3);
        List<Task> all = svc3.listTasks(SortOption.ID_ASC);
        assertEquals(List.of(1, 3), all.stream().map(Task::getId).toList());
        assertEquals("Design | Final", all.get(0).getTitle());
        assertEquals("Line 1\nLine 2 \"quoted\" café", all.get(0).getDescription());
        assertEquals(TaskStatus.COMPLETED, all.get(0).getStatus());
        assertNotNull(all.get(0).getUpdatedAt());
    }

    @Test
    void malformedJsonCreatesBackupProtectsFileAndBlocksOverwrite() throws IOException {
        Path file = tempDir.resolve("tasks.json");
        String corrupt = "{ not valid json !!!";
        Files.writeString(file, corrupt, StandardCharsets.UTF_8);

        JsonFileTaskRepository repo = new JsonFileTaskRepository(file);
        StorageLoadReport report = repo.load();
        assertTrue(report.corruptedFile());
        assertTrue(repo.isWriteProtected());
        assertNotNull(report.backupPath());
        assertTrue(Files.exists(report.backupPath()));
        assertEquals(corrupt, Files.readString(report.backupPath(), StandardCharsets.UTF_8));
        assertEquals(corrupt, Files.readString(file, StandardCharsets.UTF_8));

        TaskService service = new TaskService(repo);
        assertThrows(StorageException.class, () -> service.createTask("Must fail", "", Priority.HIGH, null));
        assertEquals(corrupt, Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void skipsInvalidRecordsWhileKeepingValidTasksAndBackingUpOriginal() throws IOException {
        Path file = tempDir.resolve("mixed.json");
        String mixed = """
                {
                  "schemaVersion": 1,
                  "nextId": 5,
                  "tasks": [
                    {
                      "id": 1,
                      "title": "Valid Task",
                      "description": "OK",
                      "priority": "HIGH",
                      "status": "PENDING",
                      "dueDate": "2026-12-30",
                      "createdAt": "2026-12-21T10:00:00",
                      "updatedAt": "2026-12-21T10:00:00"
                    },
                    {
                      "id": 2,
                      "title": "   ",
                      "priority": "LOW",
                      "status": "PENDING",
                      "createdAt": "2026-12-21T10:00:00"
                    },
                    {
                      "id": 1,
                      "title": "Duplicate",
                      "priority": "LOW",
                      "status": "PENDING",
                      "createdAt": "2026-12-21T10:00:00"
                    },
                    {
                      "id": 4,
                      "title": "Missing status",
                      "priority": "LOW",
                      "createdAt": "2026-12-21T10:00:00"
                    }
                  ]
                }
                """;
        Files.writeString(file, mixed, StandardCharsets.UTF_8);

        JsonFileTaskRepository repo = new JsonFileTaskRepository(file);
        StorageLoadReport report = repo.load();
        assertEquals(1, report.loadedCount());
        assertEquals(3, report.skippedInvalidRecords());
        assertFalse(report.corruptedFile());
        assertNotNull(report.backupPath());
        assertTrue(Files.exists(report.backupPath()));
        assertEquals(5, repo.getNextId());
    }

    @Test
    void directoryPathFailsHonestlyWithoutFalseSuccess() throws IOException {
        Path dir = tempDir.resolve("not-a-file");
        Files.createDirectories(dir);

        JsonFileTaskRepository repo = new JsonFileTaskRepository(dir);
        assertThrows(StorageException.class, repo::load);
        assertThrows(StorageException.class,
                () -> repo.add("Fail", "", Priority.LOW, TaskStatus.PENDING, null,
                        java.time.LocalDateTime.now()));
    }
}
