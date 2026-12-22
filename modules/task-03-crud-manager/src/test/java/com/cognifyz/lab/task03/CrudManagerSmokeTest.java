package com.cognifyz.lab.task03;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CrudManagerSmokeTest {

    @Test
    void launchesWithInMemoryRepositoryAndRunsBasicCrud() {
        String script = String.join("\n",
                "1", "In-memory item", "Demo", "2", "",
                "2",
                "0"
        ) + "\n";

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(script);
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            CrudManagerApp.launch(scanner, out, new String[]{"--no-color"});
        }
        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("IN-MEMORY"));
        assertTrue(output.contains("Created task #1"));
        assertTrue(output.contains("In-memory item"));
    }
}
