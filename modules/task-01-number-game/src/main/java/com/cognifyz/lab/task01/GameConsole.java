package com.cognifyz.lab.task01;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.Scanner;

/**
 * Console presentation layer for the Text-Based Game Arcade.
 * Uses {@link Scanner} with safe EOF detection so invalid inputs or closed streams never crash.
 */
public class GameConsole {
    private final Scanner scanner;
    private final PrintStream out;
    private final Random random;
    private final ConsoleStyle style;
    private final SessionStats stats = new SessionStats();

    public GameConsole(Scanner scanner, PrintStream out, Random random, ConsoleStyle style) {
        this.scanner = Objects.requireNonNull(scanner, "scanner must not be null");
        this.out = Objects.requireNonNull(out, "out must not be null");
        this.random = Objects.requireNonNull(random, "random must not be null");
        this.style = Objects.requireNonNull(style, "style must not be null");
    }

    /**
     * Runs the main interactive menu loop until the user chooses Exit or EOF is reached.
     */
    public void run() {
        out.println(style.banner("COGNIFYZ TEXT-BASED GAME ARCADE", "Level 1 - Task 1 | Guessing Game & Quiz"));

        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = readLine("Select an option (0-5): ");
            if (choice == null) {
                out.println();
                out.println(style.warn("End of input detected. Exiting cleanly."));
                break;
            }

            switch (choice.trim()) {
                case "1" -> playGuessingGameLoop();
                case "2" -> playQuizLoop();
                case "3" -> printRules();
                case "4" -> printStats();
                case "5" -> toggleColors();
                case "0" -> {
                    running = false;
                    out.println(style.success("Thanks for playing! Final session summary:"));
                    printStats();
                }
                default -> out.println(style.error("Invalid choice. Please enter a number from 0 to 5."));
            }
        }
    }

    public SessionStats getStats() {
        return stats;
    }

    private void printMainMenu() {
        out.println();
        out.println(style.heading("--- MAIN MENU ---"));
        out.println("  1. Play Number Guessing Game");
        out.println("  2. Play Programming Quiz (12 questions)");
        out.println("  3. View Game Rules");
        out.println("  4. View Session Stats & Best Scores");
        out.println("  5. Toggle ANSI Colors (currently: " + (style.isColorEnabled() ? "ON" : "OFF") + ")");
        out.println("  0. Exit");
    }

    private void playGuessingGameLoop() {
        boolean playAgain = true;
        while (playAgain) {
            Difficulty difficulty = promptDifficulty();
            if (difficulty == null) {
                return;
            }

            GuessingGame game = new GuessingGame(difficulty, random);
            out.println();
            out.println(style.heading(
                    "Number Guessing Game - " + difficulty.getLabel()
                            + " (" + difficulty.getMin() + " to " + difficulty.getMax()
                            + ", " + difficulty.getMaxAttempts() + " attempts)"));
            out.println("Guess the secret integer. Out-of-range or invalid inputs do not cost an attempt.");

            while (!game.isFinished()) {
                Integer guess = promptInteger(
                        "Attempt " + (game.getAttemptsUsed() + 1) + "/" + difficulty.getMaxAttempts()
                                + " - Enter your guess (" + difficulty.getMin() + "-" + difficulty.getMax() + "): ");
                if (guess == null) {
                    out.println(style.warn("Input ended mid-round. Returning to menu."));
                    return;
                }

                GuessFeedback fb = game.submitGuess(guess);
                switch (fb.outcome()) {
                    case OUT_OF_RANGE -> out.println(style.warn(
                            "Please stay between " + difficulty.getMin() + " and " + difficulty.getMax()
                                    + ". Attempt not counted."));
                    case TOO_LOW -> out.println("Too low! Try a higher number. ("
                            + fb.attemptsRemaining() + " attempts remaining)");
                    case TOO_HIGH -> out.println("Too high! Try a lower number. ("
                            + fb.attemptsRemaining() + " attempts remaining)");
                    case CORRECT -> {
                        stats.recordGuessingGame(true, fb.score());
                        out.println(style.success("Correct! You guessed " + fb.secretNumber()
                                + " in " + fb.attemptsUsed() + " attempt(s). Score: " + fb.score()
                                + " | Best: " + stats.getBestGuessingScore()));
                    }
                    case GAME_OVER_LOST -> {
                        stats.recordGuessingGame(false, 0);
                        out.println(style.error("Out of attempts! The secret number was "
                                + fb.secretNumber() + ". Better luck next round."));
                    }
                    case ALREADY_FINISHED -> out.println(style.warn("Round is already over."));
                }
            }

            Boolean again = promptYesNo("Play another round of Number Guessing? (y/n): ");
            playAgain = Boolean.TRUE.equals(again);
        }
    }

    private Difficulty promptDifficulty() {
        while (true) {
            out.println();
            out.println(style.heading("--- SELECT DIFFICULTY ---"));
            out.println("  1. Easy   (1-50,  10 attempts, 1.0x score)");
            out.println("  2. Medium (1-100,  7 attempts, 1.5x score)");
            out.println("  3. Hard   (1-500,  9 attempts, 2.0x score)");
            out.println("  0. Back to Main Menu");

            String input = readLine("Difficulty (0-3): ");
            if (input == null) {
                return null;
            }
            switch (input.trim()) {
                case "1" -> {
                    return Difficulty.EASY;
                }
                case "2" -> {
                    return Difficulty.MEDIUM;
                }
                case "3" -> {
                    return Difficulty.HARD;
                }
                case "0" -> {
                    return null;
                }
                default -> out.println(style.error("Please enter 1, 2, 3, or 0 to return."));
            }
        }
    }

    private void playQuizLoop() {
        boolean playAgain = true;
        while (playAgain) {
            QuizSession session = new QuizSession(QuizQuestionBank.defaultQuestions(), random);
            out.println();
            out.println(style.heading("Programming Quiz (" + session.getTotalQuestions()
                    + " shuffled questions, " + QuizSession.POINTS_PER_CORRECT + " pts each)"));

            while (session.hasNext()) {
                QuizQuestion question = session.currentQuestion();
                out.println();
                out.println("Q" + session.getCurrentQuestionNumber() + "/" + session.getTotalQuestions()
                        + ": " + question.prompt());
                List<String> options = question.options();
                for (int i = 0; i < options.size(); i++) {
                    char letter = (char) ('A' + i);
                    out.println("  " + letter + ") " + options.get(i));
                }

                Integer selected = promptOptionIndex(options.size());
                if (selected == null) {
                    out.println(style.warn("Input ended mid-quiz. Returning to menu."));
                    return;
                }

                QuizAnswerResult result = session.submitAnswer(selected);
                if (result.correct()) {
                    out.println(style.success("Correct!"));
                } else {
                    out.println(style.error("Incorrect. Correct answer: "
                            + (char) ('A' + question.correctIndex()) + ") " + question.correctOptionText()));
                }
            }

            stats.recordQuiz(session.getScore());
            printQuizSummary(session);

            Boolean again = promptYesNo("Retake the quiz with freshly shuffled questions? (y/n): ");
            playAgain = Boolean.TRUE.equals(again);
        }
    }

    private void printQuizSummary(QuizSession session) {
        out.println();
        out.println(style.heading("--- QUIZ RESULT & ANSWER REVIEW ---"));
        out.printf(Locale.ROOT, "Score: %d / %d (%d/%d correct, %.1f%%)%n",
                session.getScore(),
                session.getTotalQuestions() * QuizSession.POINTS_PER_CORRECT,
                session.getCorrectCount(),
                session.getTotalQuestions(),
                session.getPercentage());
        out.println("Rating: " + session.getPerformanceGrade());
        out.println("Best quiz score this session: " + stats.getBestQuizScore());
        out.println();

        List<QuizAnswerResult> results = session.getResults();
        for (int i = 0; i < results.size(); i++) {
            QuizAnswerResult r = results.get(i);
            String mark = r.correct() ? "[PASS]" : "[MISS]";
            out.println((i + 1) + ". " + mark + " " + r.question().prompt());
            out.println("   Your answer: " + r.selectedOptionText());
            if (!r.correct()) {
                out.println("   Correct:     " + r.question().correctOptionText());
            }
            out.println("   Note:        " + r.question().explanation());
        }
    }

    private Integer promptOptionIndex(int optionCount) {
        char maxLetter = (char) ('A' + optionCount - 1);
        while (true) {
            String raw = readLine("Your answer (A-" + maxLetter + " or 1-" + optionCount + "): ");
            if (raw == null) {
                return null;
            }
            String trimmed = raw.trim().toUpperCase(Locale.ROOT);
            if (trimmed.isEmpty()) {
                out.println(style.error("Input cannot be blank."));
                continue;
            }
            if (trimmed.length() == 1) {
                char c = trimmed.charAt(0);
                if (c >= 'A' && c < 'A' + optionCount) {
                    return c - 'A';
                }
                if (c >= '1' && c < '1' + optionCount) {
                    return c - '1';
                }
            }
            out.println(style.error("Invalid option. Enter a letter A-" + maxLetter
                    + " or a number 1-" + optionCount + "."));
        }
    }

    private Integer promptInteger(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            if (raw == null) {
                return null;
            }
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                out.println(style.error("Please enter a whole number (blank input is not allowed)."));
                continue;
            }
            try {
                return Integer.parseInt(trimmed);
            } catch (NumberFormatException ex) {
                out.println(style.error("'" + trimmed + "' is not a valid whole number. Please try again."));
            }
        }
    }

    private Boolean promptYesNo(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            if (raw == null) {
                return null;
            }
            String normalized = raw.trim().toLowerCase(Locale.ROOT);
            if ("y".equals(normalized) || "yes".equals(normalized)) {
                return true;
            }
            if ("n".equals(normalized) || "no".equals(normalized)) {
                return false;
            }
            out.println(style.error("Please answer 'y' or 'n'."));
        }
    }

    private void printRules() {
        out.println();
        out.println(style.heading("--- GAME RULES ---"));
        out.println("Number Guessing Game:");
        out.println("  - Pick Easy (1-50, 10 tries), Medium (1-100, 7 tries), or Hard (1-500, 9 tries).");
        out.println("  - You get higher/lower hints after every valid wrong guess.");
        out.println("  - Score = (base + remainingAttempts * 25) * difficultyMultiplier.");
        out.println("Programming Quiz:");
        out.println("  - 12 original Java, OOP, DSA, HTTP, and Git questions in shuffled order.");
        out.println("  - Answer using A-D or 1-4. Full answer review with explanations at the end.");
    }

    private void printStats() {
        out.println();
        out.println(style.heading("--- SESSION STATS ---"));
        out.println("  Guessing Games Played: " + stats.getGuessingGamesPlayed());
        out.println("  Guessing Games Won:    " + stats.getGuessingGamesWon());
        out.println("  Best Guessing Score:   " + stats.getBestGuessingScore());
        out.println("  Quizzes Played:        " + stats.getQuizzesPlayed());
        out.println("  Best Quiz Score:       " + stats.getBestQuizScore() + " / "
                + (QuizQuestionBank.defaultQuestions().size() * QuizSession.POINTS_PER_CORRECT));
    }

    private void toggleColors() {
        style.setColorEnabled(!style.isColorEnabled());
        out.println(style.success("ANSI colors turned " + (style.isColorEnabled() ? "ON" : "OFF") + "."));
    }

    private String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }
}
