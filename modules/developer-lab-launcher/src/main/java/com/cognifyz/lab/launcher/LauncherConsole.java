package com.cognifyz.lab.launcher;

import com.cognifyz.lab.task01.NumberGameApp;
import com.cognifyz.lab.task02.PatternGeneratorApp;
import com.cognifyz.lab.task03.CrudManagerApp;
import com.cognifyz.lab.task04.TemperatureConverterApp;
import com.cognifyz.lab.task05.PersistentManagerApp;
import com.cognifyz.lab.task06.WebScraperApp;

import java.io.PrintStream;
import java.util.Objects;
import java.util.Scanner;

/**
 * Unified console menu providing one organized entry point into all six Cognifyz Developer Lab tasks.
 * Does not replace independent per-module execution commands.
 */
public class LauncherConsole {
    private final Scanner scanner;
    private final PrintStream out;
    private final boolean colorEnabled;
    private final String[] forwardedArgs;

    public LauncherConsole(Scanner scanner, PrintStream out, boolean colorEnabled, String[] forwardedArgs) {
        this.scanner = Objects.requireNonNull(scanner, "scanner must not be null");
        this.out = Objects.requireNonNull(out, "out must not be null");
        this.colorEnabled = colorEnabled;
        this.forwardedArgs = forwardedArgs == null ? new String[0] : forwardedArgs.clone();
    }

    public void run() {
        String border = "==================================================================";
        out.println(wrap("\u001B[36;1m", border));
        out.println(wrap("\u001B[36;1m", "                    COGNIFYZ DEVELOPER LAB"));
        out.println(wrap("\u001B[36m", "       Software Development Internship Portfolio (Java 17)"));
        out.println(wrap("\u001B[36;1m", border));

        boolean running = true;
        while (running) {
            printMenu();
            out.print("Select a task to launch (0-6): ");
            out.flush();
            if (!scanner.hasNextLine()) {
                out.println();
                out.println("[!] End of input detected. Exiting Cognifyz Developer Lab.");
                break;
            }
            String choice = scanner.nextLine().trim();
            out.println();
            switch (choice) {
                case "1" -> NumberGameApp.launch(scanner, out, forwardedArgs);
                case "2" -> PatternGeneratorApp.launch(scanner, out, forwardedArgs);
                case "3" -> CrudManagerApp.launch(scanner, out, forwardedArgs);
                case "4" -> TemperatureConverterApp.launch(scanner, out, forwardedArgs);
                case "5" -> PersistentManagerApp.launch(scanner, out, forwardedArgs);
                case "6" -> WebScraperApp.launch(scanner, out, forwardedArgs);
                case "0" -> {
                    running = false;
                    out.println("[OK] Exiting Cognifyz Developer Lab. Goodbye!");
                }
                default -> out.println("[ERROR] Invalid choice. Enter a number between 0 and 6.");
            }
        }
    }

    private void printMenu() {
        out.println();
        out.println(wrap("\u001B[1m", "Level 1 - Beginner:"));
        out.println("  1. Task 01 - Number Guessing Game (+ bonus Programming Quiz)");
        out.println("  2. Task 02 - Interactive Number Pattern Generator (7 patterns)");
        out.println(wrap("\u001B[1m", "Level 2 - Intermediate:"));
        out.println("  3. Task 03 - In-Memory CRUD Task Manager (ArrayList)");
        out.println("  4. Task 04 - Temperature Converter (BigDecimal, C <-> F)");
        out.println(wrap("\u001B[1m", "Level 3 - Advanced:"));
        out.println("  5. Task 05 - Persistent Task Manager (Jackson JSON)");
        out.println("  6. Task 06 - Interactive Web Scraper (Jsoup + SSRF Guard)");
        out.println("  0. Exit");
        out.println("Tip: Every module also runs standalone via java -jar modules/<task>/target/*.jar");
    }

    private String wrap(String prefix, String text) {
        if (!colorEnabled) {
            return text;
        }
        return prefix + text + "\u001B[0m";
    }
}
