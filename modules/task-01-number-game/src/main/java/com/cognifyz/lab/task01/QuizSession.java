package com.cognifyz.lab.task01;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Manages a shuffled programming quiz session, scoring, and answer review.
 */
public class QuizSession {
    public static final int POINTS_PER_CORRECT = 10;

    private final List<QuizQuestion> questions;
    private final List<QuizAnswerResult> results = new ArrayList<>();
    private int currentIndex;
    private int correctCount;

    /**
     * Creates a quiz session with questions shuffled using the provided {@link Random}.
     */
    public QuizSession(List<QuizQuestion> questionBank, Random random) {
        Objects.requireNonNull(questionBank, "questionBank must not be null");
        Objects.requireNonNull(random, "random must not be null");
        if (questionBank.isEmpty()) {
            throw new IllegalArgumentException("Question bank must contain at least one question.");
        }
        List<QuizQuestion> shuffled = new ArrayList<>(questionBank);
        Collections.shuffle(shuffled, random);
        this.questions = List.copyOf(shuffled);
    }

    public boolean hasNext() {
        return currentIndex < questions.size();
    }

    public QuizQuestion currentQuestion() {
        if (!hasNext()) {
            throw new IllegalStateException("Quiz session has already finished.");
        }
        return questions.get(currentIndex);
    }

    /**
     * Submits a 0-based option index for the current question and advances to the next one.
     */
    public QuizAnswerResult submitAnswer(int optionIndex) {
        QuizQuestion question = currentQuestion();
        if (optionIndex < 0 || optionIndex >= question.options().size()) {
            throw new IllegalArgumentException(
                    "Option index must be between 0 and " + (question.options().size() - 1));
        }
        boolean correct = optionIndex == question.correctIndex();
        if (correct) {
            correctCount++;
        }
        QuizAnswerResult result = new QuizAnswerResult(question, optionIndex, correct);
        results.add(result);
        currentIndex++;
        return result;
    }

    public int getCurrentQuestionNumber() {
        return currentIndex + 1;
    }

    public int getTotalQuestions() {
        return questions.size();
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getScore() {
        return correctCount * POINTS_PER_CORRECT;
    }

    public double getPercentage() {
        return (correctCount * 100.0) / questions.size();
    }

    public List<QuizAnswerResult> getResults() {
        return List.copyOf(results);
    }

    public List<QuizQuestion> getQuestions() {
        return questions;
    }

    /**
     * Returns a performance rating message based on percentage score.
     */
    public String getPerformanceGrade() {
        double pct = getPercentage();
        if (pct >= 90.0) {
            return "Excellent mastery";
        } else if (pct >= 75.0) {
            return "Strong result";
        } else if (pct >= 50.0) {
            return "Solid start - review missed topics";
        } else {
            return "Keep practicing - check the explanations below";
        }
    }
}
