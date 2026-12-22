package com.cognifyz.lab.task05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PersistentManagerSmokeTest {

    @TempDir
    Path tempDir;

    @Test
    void persistsAcrossTwoSeparateConsoleLaunches() {
        Path dataFile = tempDir.resolve("tasks.json");

        String run1 = String.join("\n",
                "1", "Ship portfolio", "Verify JSON persistence", "3", "2026-12-30",
                "0"
        ) + "\n";
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        try (Scanner s = new Scanner(run1);
             PrintStream p = new PrintStream(out1, true, StandardCharsets.UTF_8)) {
            PersistentManagerApp.launch(s, p, new String[]{"--no-color", "--data-file=" + dataFile});
        }
        assertTrue(Files.exists(dataFile));
        assertTrue(out1.toString(StandardCharsets.UTF_8).contains("[saved to JSON]"));

        String run2 = String.join("\n", "2", "9", "0") + "\n";
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();
        try (Scanner s = new Scanner(run2);
             PrintStream p = new PrintStream(out2, true, StandardCharsets.UTF_8)) {
            PersistentManagerApp.launch(s, p, new String[]{"--no-color", "--data-file=" + dataFile});
        }
        String text2 = out2.toString(StandardCharsets.UTF_8);
        assertTrue(text2.contains("Loaded 1 task(s) from JSON storage."));
        assertTrue(text2.contains("Ship portfolio"));
        assertTrue(text2.contains("Schema version:  1"));
    }
}
