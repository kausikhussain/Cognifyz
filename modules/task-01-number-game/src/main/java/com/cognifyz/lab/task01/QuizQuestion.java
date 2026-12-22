package com.cognifyz.lab.task01;

import java.util.List;
import java.util.Objects;

/**
 * Immutable multiple-choice programming question.
 */
public record QuizQuestion(
        String prompt,
        List<String> options,
        int correctIndex,
        String explanation
) {
    public QuizQuestion {
        Objects.requireNonNull(prompt, "prompt must not be null");
        Objects.requireNonNull(options, "options must not be null");
        Objects.requireNonNull(explanation, "explanation must not be null");
        options = List.copyOf(options);
        if (options.size() < 2) {
            throw new IllegalArgumentException("A question must have at least two options.");
        }
        if (correctIndex < 0 || correctIndex >= options.size()) {
            throw new IllegalArgumentException("correctIndex out of bounds.");
        }
    }

    public String correctOptionText() {
        return options.get(correctIndex);
    }
}
