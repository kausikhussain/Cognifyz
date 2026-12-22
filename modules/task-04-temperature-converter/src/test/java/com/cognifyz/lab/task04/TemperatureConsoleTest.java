package com.cognifyz.lab.task04;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TemperatureConsoleTest {

    @Test
    void handlesBadInputsRecordsHistoryClearsAndExits() {
        String script = String.join("\n",
                "bad",
                "1", "", "abc", "NaN", "Infinity", "-300", "100", "n",
                "2", "-460", "32", "n",
                "3",
                "4",
                "0"
        ) + "\n";

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(script);
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            TemperatureConsole console = new TemperatureConsole(scanner, out, new ConsoleStyle(false));
            console.run();
            assertEquals(0, console.getHistory().size());
        }

        String text = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Invalid choice"));
        assertTrue(text.contains("cannot be blank"));
        assertTrue(text.contains("not a valid decimal number"));
        assertTrue(text.contains("NaN and Infinity"));
        assertTrue(text.contains("below absolute zero"));
        assertTrue(text.contains("100.00 °C = 212.00 °F"));
        assertTrue(text.contains("32.00 °F = 0.00 °C"));
        assertTrue(text.contains("Session history cleared"));
    }

    @Test
    void handlesImmediateEofGracefully() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner("");
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            new TemperatureConsole(scanner, out, new ConsoleStyle(false)).run();
        }
        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("End of input detected"));
    }
}
