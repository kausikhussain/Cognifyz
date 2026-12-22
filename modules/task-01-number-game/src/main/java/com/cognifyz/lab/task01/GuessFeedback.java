package com.cognifyz.lab.task01;

/**
 * Immutable result returned after submitting a guess.
 */
public record GuessFeedback(
        GuessOutcome outcome,
        int guess,
        int attemptsUsed,
        int attemptsRemaining,
        int score,
        int secretNumber
) {
}
