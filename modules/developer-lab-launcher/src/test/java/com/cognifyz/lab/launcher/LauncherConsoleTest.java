package com.cognifyz.lab.launcher;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LauncherConsoleTest {

    @Test
    void launchesSubtaskAndReturnsCleanlyToLauncherMenu() {
        // Invalid choice -> Task 04 -> convert 0 C -> exit Task 04 -> exit Launcher
        String script = String.join("\n",
                "99",
                "4",
                "1", "0", "n",
                "0",
                "0"
        ) + "\n";

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(script);
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            new LauncherConsole(scanner, out, false, new String[]{"--no-color"}).run();
        }
        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("COGNIFYZ DEVELOPER LAB"));
        assertTrue(output.contains("Invalid choice"));
        assertTrue(output.contains("0.00 °C = 32.00 °F"));
        assertTrue(output.contains("Exiting Cognifyz Developer Lab"));
    }
}
