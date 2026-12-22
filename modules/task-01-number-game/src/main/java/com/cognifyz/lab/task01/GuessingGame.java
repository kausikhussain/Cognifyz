package com.cognifyz.lab.task01;

import java.util.Objects;
import java.util.Random;

/**
 * Core logic for the Number Guessing Game, independent of console I/O.
 * A {@link Random} source is injected so tests can reproduce exact secret numbers.
 */
public class GuessingGame {
    private final Difficulty difficulty;
    private final int secretNumber;
    private int attemptsUsed;
    private boolean finished;
    private boolean won;
    private int finalScore;

    /**
     * Creates a new game round using the supplied random generator.
     */
    public GuessingGame(Difficulty difficulty, Random random) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty must not be null");
        Objects.requireNonNull(random, "random must not be null");
        int span = difficulty.getMax() - difficulty.getMin() + 1;
        this.secretNumber = difficulty.getMin() + random.nextInt(span);
    }

    /**
     * Creates a new game round with an explicit secret number (validated within range).
     */
    GuessingGame(Difficulty difficulty, int secretNumber) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty must not be null");
        if (secretNumber < difficulty.getMin() || secretNumber > difficulty.getMax()) {
            throw new IllegalArgumentException(
                    "Secret number must be between " + difficulty.getMin() + " and " + difficulty.getMax());
        }
        this.secretNumber = secretNumber;
    }

    /**
     * Evaluates a player's numeric guess and updates game state.
     * Out-of-range guesses do not consume an attempt.
     */
    public GuessFeedback submitGuess(int guess) {
        if (finished) {
            return feedback(GuessOutcome.ALREADY_FINISHED, guess);
        }

        if (guess < difficulty.getMin() || guess > difficulty.getMax()) {
            return feedback(GuessOutcome.OUT_OF_RANGE, guess);
        }

        attemptsUsed++;
        int remaining = difficulty.getMaxAttempts() - attemptsUsed;

        if (guess == secretNumber) {
            finished = true;
            won = true;
            // Reward remaining attempts and difficulty multiplier.
            finalScore = (int) Math.round((difficulty.getBaseScore() + remaining * 25.0) * difficulty.getMultiplier());
            return feedback(GuessOutcome.CORRECT, guess);
        } else if (remaining <= 0) {
            finished = true;
            won = false;
            finalScore = 0;
            return feedback(GuessOutcome.GAME_OVER_LOST, guess);
        } else if (guess < secretNumber) {
            return feedback(GuessOutcome.TOO_LOW, guess);
        } else {
            return feedback(GuessOutcome.TOO_HIGH, guess);
        }
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getSecretNumber() {
        return secretNumber;
    }

    public int getAttemptsUsed() {
        return attemptsUsed;
    }

    public int getAttemptsRemaining() {
        return difficulty.getMaxAttempts() - attemptsUsed;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isWon() {
        return won;
    }

    public int getFinalScore() {
        return finalScore;
    }

    private GuessFeedback feedback(GuessOutcome outcome, int guess) {
        return new GuessFeedback(outcome, guess, attemptsUsed, getAttemptsRemaining(), finalScore, secretNumber);
    }
}
