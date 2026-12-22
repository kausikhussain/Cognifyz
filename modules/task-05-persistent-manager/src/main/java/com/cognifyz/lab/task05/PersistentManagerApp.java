package com.cognifyz.lab.task05;

import com.cognifyz.lab.tasks.core.service.TaskService;
import com.cognifyz.lab.tasks.core.ui.ConsoleStyle;
import com.cognifyz.lab.tasks.core.ui.TaskManagerConsole;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Entry point for Level 3, Task 05: Persistent JSON CRUD Task Manager.
 * Reuses {@code task-manager-core} with {@link JsonFileTaskRepository}.
 */
public final class PersistentManagerApp {
    public static final String DEFAULT_DATA_FILE = "data/tasks.json";

    private PersistentManagerApp() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            launch(scanner, System.out, args);
        }
    }

    /**
     * Launches Task 05 using caller-owned streams (allows reuse by the unified launcher).
     */
    public static void launch(Scanner scanner, PrintStream out, String[] args) {
        ConsoleStyle style = new ConsoleStyle(ConsoleStyle.detectDefaultColorSupport(args));
        Path dataFile = resolveDataFile(args);
        JsonFileTaskRepository repository = new JsonFileTaskRepository(dataFile);

        StringBuilder startupNotice = new StringBuilder();
        startupNotice.append("Storage file: ").append(repository.getStoragePath());
        try {
            StorageLoadReport report = repository.load();
            startupNotice.append(System.lineSeparator())
                    .append(style.success("Loaded " + report.loadedCount() + " task(s) from JSON storage."));
            for (String warning : report.warnings()) {
                startupNotice.append(System.lineSeparator()).append(style.warn(warning));
            }
        } catch (StorageException ex) {
            startupNotice.append(System.lineSeparator())
                    .append(style.error("Could not load storage file: " + ex.getMessage()));
        }

        TaskService service = new TaskService(repository);
        TaskManagerConsole.Config config = new TaskManagerConsole.Config(
                "COGNIFYZ PERSISTENT TASK MANAGER",
                "Level 3 - Task 05 | Jackson JSON Persistence",
                startupNotice.toString(),
                " [saved to JSON]",
                () -> buildStorageInfo(repository)
        );
        new TaskManagerConsole(scanner, out, service, style, config).run();
    }

    static Path resolveDataFile(String[] args) {
        for (int i = 0; i < args.length; i++) {
            if ("--data-file".equalsIgnoreCase(args[i]) && i + 1 < args.length) {
                return Path.of(args[i + 1]);
            }
            if (args[i].startsWith("--data-file=")) {
                return Path.of(args[i].substring("--data-file=".length()));
            }
        }
        return Path.of(DEFAULT_DATA_FILE);
    }

    private static List<String> buildStorageInfo(JsonFileTaskRepository repository) {
        List<String> lines = new ArrayList<>();
        lines.add("Path:            " + repository.getStoragePath());
        lines.add("Schema version:  " + JsonFileTaskRepository.SCHEMA_VERSION);
        lines.add("Tasks stored:    " + repository.count());
        lines.add("Next task ID:    " + repository.getNextId());
        lines.add("Write-protected: " + (repository.isWriteProtected() ? "YES (corruption recovery mode)" : "NO"));
        StorageLoadReport report = repository.getLastLoadReport();
        if (report.backupPath() != null) {
            lines.add("Backup file:     " + report.backupPath());
        }
        return lines;
    }
}
