package com.cognifyz.lab.task01;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuessingGameTest {

    @Test
    void injectedRandomProducesDeterministicSecretNumber() {
        GuessingGame game1 = new GuessingGame(Difficulty.MEDIUM, new Random(42L));
        GuessingGame game2 = new GuessingGame(Difficulty.MEDIUM, new Random(42L));
        assertEquals(game1.getSecretNumber(), game2.getSecretNumber());
        assertTrue(game1.getSecretNumber() >= Difficulty.MEDIUM.getMin());
        assertTrue(game1.getSecretNumber() <= Difficulty.MEDIUM.getMax());
    }

    @Test
    void correctGuessWinsAndComputesScore() {
        GuessingGame game = new GuessingGame(Difficulty.EASY, 25);
        GuessFeedback fb = game.submitGuess(25);

        assertEquals(GuessOutcome.CORRECT, fb.outcome());
        assertEquals(1, fb.attemptsUsed());
        assertEquals(9, fb.attemptsRemaining());
        assertTrue(game.isFinished());
        assertTrue(game.isWon());
        assertEquals((100 + 9 * 25), fb.score());
    }

    @Test
    void tooLowAndTooHighFeedbackWorkProperly() {
        GuessingGame game = new GuessingGame(Difficulty.MEDIUM, 50);

        GuessFeedback low = game.submitGuess(20);
        assertEquals(GuessOutcome.TOO_LOW, low.outcome());
        assertEquals(1, low.attemptsUsed());
        assertEquals(6, low.attemptsRemaining());

        GuessFeedback high = game.submitGuess(80);
        assertEquals(GuessOutcome.TOO_HIGH, high.outcome());
        assertEquals(2, high.attemptsUsed());
        assertEquals(5, high.attemptsRemaining());
        assertFalse(game.isFinished());
    }

    @Test
    void outOfRangeGuessDoesNotConsumeAttempt() {
        GuessingGame game = new GuessingGame(Difficulty.EASY, 10);

        GuessFeedback below = game.submitGuess(0);
        GuessFeedback above = game.submitGuess(51);

        assertEquals(GuessOutcome.OUT_OF_RANGE, below.outcome());
        assertEquals(GuessOutcome.OUT_OF_RANGE, above.outcome());
        assertEquals(0, game.getAttemptsUsed());
        assertEquals(Difficulty.EASY.getMaxAttempts(), game.getAttemptsRemaining());
    }

    @Test
    void reachingMaxAttemptsEndsGameAsLoss() {
        GuessingGame game = new GuessingGame(Difficulty.MEDIUM, 100);
        GuessFeedback last = null;
        for (int i = 1; i <= Difficulty.MEDIUM.getMaxAttempts(); i++) {
            last = game.submitGuess(i);
        }

        assertEquals(GuessOutcome.GAME_OVER_LOST, last.outcome());
        assertEquals(0, last.attemptsRemaining());
        assertEquals(0, last.score());
        assertTrue(game.isFinished());
        assertFalse(game.isWon());
        assertEquals(GuessOutcome.ALREADY_FINISHED, game.submitGuess(100).outcome());
    }

    @Test
    void constructorRejectsSecretOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> new GuessingGame(Difficulty.EASY, 51));
    }

    @Test
    void sessionStatsTracksBestScoreAcrossReplays() {
        SessionStats stats = new SessionStats();
        stats.recordGuessingGame(true, 180);
        stats.recordGuessingGame(false, 0);
        stats.recordGuessingGame(true, 320);
        stats.recordGuessingGame(true, 210);

        assertEquals(4, stats.getGuessingGamesPlayed());
        assertEquals(3, stats.getGuessingGamesWon());
        assertEquals(320, stats.getBestGuessingScore());
    }

    @Test
    void quizBankContainsAtLeastTenQuestions() {
        List<QuizQuestion> bank = QuizQuestionBank.defaultQuestions();
        assertTrue(bank.size() >= 10);
    }
}
