package com.cognifyz.lab.task01;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Scanner;

/**
 * Entry point for Level 1, Task 01: Number Guessing Game (with bonus Programming Quiz).
 */
public final class NumberGameApp {
    private NumberGameApp() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            launch(scanner, System.out, args);
        }
    }

    /**
     * Launches Task 01 using caller-owned streams (allows reuse by the unified launcher without closing System.in).
     */
    public static void launch(Scanner scanner, PrintStream out, String[] args) {
        ConsoleStyle style = new ConsoleStyle(ConsoleStyle.detectDefaultColorSupport(args));
        GameConsole console = new GameConsole(scanner, out, new Random(), style);
        console.run();
    }
}
