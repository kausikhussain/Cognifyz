package com.cognifyz.lab.tasks.core;

import com.cognifyz.lab.tasks.core.repository.InMemoryTaskRepository;
import com.cognifyz.lab.tasks.core.service.TaskService;
import com.cognifyz.lab.tasks.core.ui.ConsoleStyle;
import com.cognifyz.lab.tasks.core.ui.TaskManagerConsole;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskManagerConsoleTest {

    @Test
    void rejectsInvalidCalendarDatesStrictly() {
        assertThrows(DateTimeParseException.class, () -> TaskManagerConsole.parseStrictDate("2026-02-30"));
    }

    @Test
    void fullCrudConsoleFlowAndEofWorkCleanly() {
        String script = String.join("\n",
                "99", "2",
                "1", "", "Write Tests", "Desc", "bad", "3", "2026-02-30", "2026-12-28",
                "2", "3", "1",
                "4", "1", "", "", "", "3", "",
                "6", "Write",
                "7", "3",
                "8", "3",
                "5", "1", "n",
                "5", "1", "y",
                "0"
        ) + "\n";

        TaskService service = new TaskService(new InMemoryTaskRepository());
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        TaskManagerConsole.Config config = new TaskManagerConsole.Config(
                "TEST MANAGER", "Unit", "Notice", "", null);

        try (Scanner scanner = new Scanner(script);
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            new TaskManagerConsole(scanner, out, service, new ConsoleStyle(false), config).run();
        }
        String text = buffer.toString(StandardCharsets.UTF_8);
        assertEquals(0, service.count());
        assertTrue(text.contains("Created task #1"));
        assertTrue(text.contains("Updated task #1"));
        assertTrue(text.contains("Deletion cancelled"));
        assertTrue(text.contains("Deleted task #1"));
    }

    @Test
    void handlesImmediateEofGracefully() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        TaskManagerConsole.Config config = new TaskManagerConsole.Config(
                "TEST", "Unit", "", "", null);
        try (Scanner scanner = new Scanner("");
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            new TaskManagerConsole(scanner, out, new TaskService(new InMemoryTaskRepository()),
                    new ConsoleStyle(false), config).run();
        }
        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("End of input detected"));
    }
}
