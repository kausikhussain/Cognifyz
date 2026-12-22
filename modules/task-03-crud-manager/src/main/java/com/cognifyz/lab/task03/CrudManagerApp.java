package com.cognifyz.lab.task03;

import com.cognifyz.lab.tasks.core.repository.InMemoryTaskRepository;
import com.cognifyz.lab.tasks.core.service.TaskService;
import com.cognifyz.lab.tasks.core.ui.ConsoleStyle;
import com.cognifyz.lab.tasks.core.ui.TaskManagerConsole;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Entry point for Level 2, Task 03: In-Memory CRUD Task Manager (ArrayList-backed).
 */
public final class CrudManagerApp {
    private CrudManagerApp() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            launch(scanner, System.out, args);
        }
    }

    /**
     * Launches Task 03 using caller-owned streams (allows reuse by the unified launcher).
     */
    public static void launch(Scanner scanner, PrintStream out, String[] args) {
        ConsoleStyle style = new ConsoleStyle(ConsoleStyle.detectDefaultColorSupport(args));
        TaskService service = new TaskService(new InMemoryTaskRepository());
        TaskManagerConsole.Config config = new TaskManagerConsole.Config(
                "COGNIFYZ TASK MANAGER (IN-MEMORY)",
                "Level 2 - Task 03 | ArrayList Repository",
                "Note: Tasks live in memory for this session only. Use Task 05 for JSON persistence.",
                "",
                null
        );
        new TaskManagerConsole(scanner, out, service, style, config).run();
    }
}
