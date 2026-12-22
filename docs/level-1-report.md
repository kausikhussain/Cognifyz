# Level 1 Report — Beginner (Task 01 & Task 02)

## 1. Introduction
Level 1 covers programming fundamentals in Java 17: conditional branching, loops, random number generation, user-input validation, method decomposition, and deterministic unit testing.

## 2. Official Objectives (`SOFTWARE DEVELOPMENT.pdf`)
- **Task 01 (p. 6):** Implement a simple text-based game using conditional statements for game logic.
- **Task 02 (p. 7):** Utilize loops to control the structure of number patterns.

## 3. Technical Approach & Implementation Details

### Task 01 — `modules/task-01-number-game`
- **Primary mode:** Number Guessing Game (`Easy`: 1–50 / 10 tries / 1.0x, `Medium`: 1–100 / 7 tries / 1.5x, `Hard`: 1–500 / 9 tries / 2.0x) with higher/lower feedback, attempt-based scoring, session best score, and replay.
- **Bonus mode:** 12-question shuffled Programming Quiz (`QuizQuestionBank`, `QuizSession`) covering Java, OOP, DSA, HTTP, and Git with full answer review and explanations.
- **Key classes:** `GuessingGame`, `Difficulty`, `GuessOutcome`, `GuessFeedback`, `QuizSession`, `QuizQuestion`, `SessionStats`, `GameConsole`, `NumberGameApp`.
- **Design decision:** `Random` is injected into both `GuessingGame` and `QuizSession` for reproducible tests. Out-of-range and invalid inputs never consume attempts. `NumberGameApp.launch(...)` lets the unified launcher reuse Task 01 without closing `System.in`.

### Task 02 — `modules/task-02-pattern-generator`
- **7 dynamic patterns** (5 required + 2 bonus): Increasing Number Triangle, Repeated-Row Number Pyramid, Inverted Number Pyramid, Palindromic Number Pyramid, Number Diamond (bonus), Floyd's Triangle, and Pascal's Triangle (bonus).
- **Key classes:** `PatternType`, `PatternGenerator`, `PatternConsole`, `PatternGeneratorApp`.
- **Design decision:** Every generator uses nested `for` loops and returns a `\n`-delimited `String` with zero trailing spaces for exact character-by-character testing. Centered layouts compute `gap = (cellWidth % 2 == 1) ? 1 : 2` so `(cellWidth + gap) / 2` is always an exact integer stride. Pascal's triangle uses `long` arithmetic capped at 13 rows (`C(12,6) = 924`, ≤ 51 columns).

## 4. Testing, Coverage & Evidence
- **Task 01:** 16 / 16 JUnit 5 tests passing (`GuessingGame`: 95.0%, `Difficulty`: 100%, `QuizQuestionBank`: 100%, module total incl. `GameConsole`: 67.2% line coverage).
- **Task 02:** 14 / 14 JUnit 5 tests passing (`PatternGenerator`: **100%**, module total: **96.8%** line / 91.9% branch coverage).
- **Checkstyle:** 0 violations across main and test sources.
- **Transcripts:** [`evidence/level-1/task-01-demo.txt`](../evidence/level-1/task-01-demo.txt) and [`evidence/level-1/task-02-demo.txt`](../evidence/level-1/task-02-demo.txt).

## 5. Limitations & Conclusion
Session scores live in memory only, and pattern row limits cap output width for 80-column terminals. Both Level 1 modules build, pass all automated checks, and run independently.
