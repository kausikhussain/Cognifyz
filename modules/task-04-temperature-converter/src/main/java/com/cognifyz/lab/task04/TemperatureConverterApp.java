package com.cognifyz.lab.task04;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Entry point for Level 2, Task 04: Temperature Converter.
 */
public final class TemperatureConverterApp {
    private TemperatureConverterApp() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            launch(scanner, System.out, args);
        }
    }

    /**
     * Launches Task 04 using caller-owned streams (allows reuse by the unified launcher).
     */
    public static void launch(Scanner scanner, PrintStream out, String[] args) {
        ConsoleStyle style = new ConsoleStyle(ConsoleStyle.detectDefaultColorSupport(args));
        new TemperatureConsole(scanner, out, style).run();
    }
}
