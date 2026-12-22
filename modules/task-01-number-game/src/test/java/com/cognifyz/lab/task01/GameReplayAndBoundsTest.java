package com.cognifyz.lab.task01;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameReplayAndBoundsTest {

    @Test
    void generatedSecretsAlwaysStayWithinDifficultyBounds() {
        Random seeded = new Random(2026L);
        for (Difficulty difficulty : Difficulty.values()) {
            for (int i = 0; i < 200; i++) {
                GuessingGame game = new GuessingGame(difficulty, seeded);
                assertTrue(game.getSecretNumber() >= difficulty.getMin());
                assertTrue(game.getSecretNumber() <= difficulty.getMax());
            }
        }
    }

    @Test
    void replayFlowPlaysTwoRoundsAndUpdatesSessionBestScore() {
        Random preview = new Random(99L);
        int secret1 = 1 + preview.nextInt(Difficulty.EASY.getMax());
        int secret2 = 1 + preview.nextInt(Difficulty.MEDIUM.getMax());

        String script = String.join("\n",
                "1",
                "1", String.valueOf(secret1),
                "y",
                "2", String.valueOf(secret2),
                "n",
                "0"
        ) + "\n";

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(script);
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            GameConsole console = new GameConsole(scanner, out, new Random(99L), new ConsoleStyle(false));
            console.run();
            assertEquals(2, console.getStats().getGuessingGamesPlayed());
            assertEquals(2, console.getStats().getGuessingGamesWon());
            assertTrue(console.getStats().getBestGuessingScore() > 0);
        }
        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("Final session summary"));
    }
}
