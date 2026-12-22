package com.cognifyz.lab.task01;

/**
 * Tracks session statistics across multiple rounds of the guessing game and quiz.
 */
public class SessionStats {
    private int guessingGamesPlayed;
    private int guessingGamesWon;
    private int bestGuessingScore;
    private int quizzesPlayed;
    private int bestQuizScore;

    public void recordGuessingGame(boolean won, int score) {
        guessingGamesPlayed++;
        if (won) {
            guessingGamesWon++;
            if (score > bestGuessingScore) {
                bestGuessingScore = score;
            }
        }
    }

    public void recordQuiz(int score) {
        quizzesPlayed++;
        if (score > bestQuizScore) {
            bestQuizScore = score;
        }
    }

    public int getGuessingGamesPlayed() {
        return guessingGamesPlayed;
    }

    public int getGuessingGamesWon() {
        return guessingGamesWon;
    }

    public int getBestGuessingScore() {
        return bestGuessingScore;
    }

    public int getQuizzesPlayed() {
        return quizzesPlayed;
    }

    public int getBestQuizScore() {
        return bestQuizScore;
    }
}
