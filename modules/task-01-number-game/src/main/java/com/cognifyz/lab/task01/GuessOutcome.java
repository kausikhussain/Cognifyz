package com.cognifyz.lab.task01;

/**
 * Outcome produced when evaluating a single guess in {@link GuessingGame}.
 */
public enum GuessOutcome {
    TOO_LOW,
    TOO_HIGH,
    CORRECT,
    OUT_OF_RANGE,
    GAME_OVER_LOST,
    ALREADY_FINISHED
}
