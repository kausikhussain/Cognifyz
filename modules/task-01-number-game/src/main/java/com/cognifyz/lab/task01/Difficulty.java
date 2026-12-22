package com.cognifyz.lab.task01;

/**
 * Difficulty settings for the Number Guessing Game.
 */
public enum Difficulty {
    EASY("Easy", 1, 50, 10, 100, 1.0),
    MEDIUM("Medium", 1, 100, 7, 150, 1.5),
    HARD("Hard", 1, 500, 9, 250, 2.0);

    private final String label;
    private final int min;
    private final int max;
    private final int maxAttempts;
    private final int baseScore;
    private final double multiplier;

    Difficulty(String label, int min, int max, int maxAttempts, int baseScore, double multiplier) {
        this.label = label;
        this.min = min;
        this.max = max;
        this.maxAttempts = maxAttempts;
        this.baseScore = baseScore;
        this.multiplier = multiplier;
    }

    public String getLabel() {
        return label;
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public int getBaseScore() {
        return baseScore;
    }

    public double getMultiplier() {
        return multiplier;
    }
}
