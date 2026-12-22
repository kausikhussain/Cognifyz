package com.cognifyz.lab.launcher;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Entry point for the unified Cognifyz Developer Lab launcher.
 */
public final class LauncherApp {
    private LauncherApp() {
    }

    public static void main(String[] args) {
        boolean color = detectColor(args);
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            new LauncherConsole(scanner, System.out, color, args).run();
        }
    }

    private static boolean detectColor(String[] args) {
        for (String arg : args) {
            if ("--no-color".equalsIgnoreCase(arg)) {
                return false;
            }
            if ("--color".equalsIgnoreCase(arg)) {
                return true;
            }
        }
        String noColor = System.getenv("NO_COLOR");
        return (noColor == null || noColor.isEmpty()) && System.console() != null;
    }
}
