package com.cognifyz.lab.task01;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameConsoleTest {

    @Test
    void handlesInvalidInputsPlayAndExitCleanly() {
        Random seededForSecret = new Random(7L);
        int expectedSecret = 1 + seededForSecret.nextInt(Difficulty.EASY.getMax());

        // Menu: bad choice -> play guessing game -> invalid diff -> Easy -> bad text -> blank -> out-of-range -> win -> no replay -> exit
        String script = String.join("\n",
                "abc",
                "1",
                "99",
                "1",
                "notANumber",
                "",
                "999",
                String.valueOf(expectedSecret),
                "n",
                "0"
        ) + "\n";

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(script);
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            GameConsole console = new GameConsole(scanner, out, new Random(7L), new ConsoleStyle(false));
            console.run();

            assertEquals(1, console.getStats().getGuessingGamesPlayed());
            assertEquals(1, console.getStats().getGuessingGamesWon());
        }

        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Invalid choice"));
        assertTrue(output.contains("not a valid whole number"));
        assertTrue(output.contains("Attempt not counted"));
        assertTrue(output.contains("Correct!"));
        assertTrue(output.contains("Thanks for playing!"));
    }

    @Test
    void handlesImmediateEofWithoutCrashing() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner("");
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            GameConsole console = new GameConsole(scanner, out, new Random(1L), new ConsoleStyle(false));
            console.run();
        }
        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("End of input detected"));
    }
}
