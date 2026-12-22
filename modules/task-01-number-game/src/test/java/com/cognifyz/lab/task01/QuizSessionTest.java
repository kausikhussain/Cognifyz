package com.cognifyz.lab.task01;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizSessionTest {

    @Test
    void shuffleIsDeterministicWithSeededRandom() {
        List<QuizQuestion> bank = QuizQuestionBank.defaultQuestions();
        QuizSession s1 = new QuizSession(bank, new Random(123L));
        QuizSession s2 = new QuizSession(bank, new Random(123L));
        assertEquals(s1.getQuestions(), s2.getQuestions());
    }

    @Test
    void scoringAndAnswerReviewMatchSubmittedAnswers() {
        List<QuizQuestion> miniBank = List.of(
                new QuizQuestion("Q1", List.of("A", "B"), 0, "Exp 1"),
                new QuizQuestion("Q2", List.of("A", "B"), 1, "Exp 2")
        );
        QuizSession session = new QuizSession(miniBank, new Random(1L));

        QuizQuestion first = session.currentQuestion();
        QuizAnswerResult r1 = session.submitAnswer(first.correctIndex());
        assertTrue(r1.correct());

        QuizQuestion second = session.currentQuestion();
        int wrongIndex = (second.correctIndex() + 1) % second.options().size();
        QuizAnswerResult r2 = session.submitAnswer(wrongIndex);
        assertFalse(r2.correct());

        assertFalse(session.hasNext());
        assertEquals(1, session.getCorrectCount());
        assertEquals(QuizSession.POINTS_PER_CORRECT, session.getScore());
        assertEquals(50.0, session.getPercentage(), 0.001);
        assertEquals(2, session.getResults().size());
        assertTrue(session.getPerformanceGrade().contains("Solid"));
        assertEquals(QuizSession.POINTS_PER_CORRECT, session.getScore());
    }

    @Test
    void invalidOptionIndexAndFinishedSessionThrow() {
        QuizSession session = new QuizSession(
                List.of(new QuizQuestion("Q1", List.of("Yes", "No"), 0, "Exp")),
                new Random(0L));

        assertThrows(IllegalArgumentException.class, () -> session.submitAnswer(5));
        assertThrows(IllegalArgumentException.class, () -> session.submitAnswer(-1));
        session.submitAnswer(0);
        assertThrows(IllegalStateException.class, session::currentQuestion);
    }

    @Test
    void emptyQuestionBankIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new QuizSession(List.of(), new Random(0L)));
    }
}
