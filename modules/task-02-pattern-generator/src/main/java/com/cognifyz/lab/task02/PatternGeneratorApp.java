package com.cognifyz.lab.task02;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Entry point for Level 1, Task 02: Interactive Number Pattern Generator.
 */
public final class PatternGeneratorApp {
    private PatternGeneratorApp() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            launch(scanner, System.out, args);
        }
    }

    /**
     * Launches Task 02 using caller-owned streams (allows reuse by the unified launcher without closing System.in).
     */
    public static void launch(Scanner scanner, PrintStream out, String[] args) {
        ConsoleStyle style = new ConsoleStyle(ConsoleStyle.detectDefaultColorSupport(args));
        PatternConsole console = new PatternConsole(scanner, out, style);
        console.run();
    }
}
