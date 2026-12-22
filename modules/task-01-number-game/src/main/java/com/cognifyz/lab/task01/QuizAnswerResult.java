package com.cognifyz.lab.task01;

/**
 * Recorded outcome for a single answered quiz question.
 */
public record QuizAnswerResult(
        QuizQuestion question,
        int selectedIndex,
        boolean correct
) {
    public String selectedOptionText() {
        return question.options().get(selectedIndex);
    }
}
