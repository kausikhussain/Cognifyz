package com.cognifyz.lab.task02;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PatternConsoleTest {

    @Test
    void handlesInvalidMenuInvalidRowsValidPatternAndExit() {
        String script = String.join("\n",
                "99",
                "xyz",
                "4",
                "",
                "12",
                "abc",
                "3",
                "0"
        ) + "\n";

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(script);
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            PatternConsole console = new PatternConsole(scanner, out, new ConsoleStyle(false));
            console.run();
        }

        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Invalid selection"));
        assertTrue(output.contains("cannot be blank"));
        assertTrue(output.contains("between 1 and 9"));
        assertTrue(output.contains("not a valid whole number"));
        assertTrue(output.contains("1 2 3 2 1"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void handlesEofGracefully() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner("4\n");
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            PatternConsole console = new PatternConsole(scanner, out, new ConsoleStyle(false));
            console.run();
        }
        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("End of input detected"));
    }
}
