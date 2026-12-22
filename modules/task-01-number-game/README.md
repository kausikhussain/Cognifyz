# Task 01 — Number Guessing Game (with Bonus Programming Quiz)

- **Level:** Level 1 — Beginner
- **Official Objective:** Implement a simple game using conditional statements (`if`/`else`, `switch`) for game logic.
- **Entry Point:** `com.cognifyz.lab.task01.NumberGameApp`

## Problem Statement & Approach

The primary game is a complete console-based **Number Guessing Game** with three difficulty levels (Easy `1–50` / 10 tries, Medium `1–100` / 7 tries, Hard `1–500` / 9 tries), higher/lower hints, attempt-based scoring, session best score, and replay. A **12-question shuffled Programming Quiz** (preserved from the initial build) is included as a bonus second arcade mode.

Core rules live inside `GuessingGame` and `QuizSession` with an injected `java.util.Random` so tests are deterministic and independent of console I/O.

## Input Validation & Error Handling

- Non-numeric, blank, and out-of-range guesses re-prompt cleanly without consuming an attempt.
- Invalid menu choices and invalid quiz options (`A–D` / `1–4`) are handled gracefully.
- End-of-input (`Ctrl+D` / `Ctrl+Z`) exits cleanly with status 0.

## Build & Run

```bash
# Build & test (from repo root)
./mvnw -pl modules/task-01-number-game verify

# Run independently
java -jar modules/task-01-number-game/target/task-01-number-game-1.0.0.jar
```

Optional flag: `--no-color` (or `NO_COLOR=1`).

## Testing & Known Limitations

- Verified with JUnit 5 tests covering winning/losing paths, hints, out-of-range handling, 200-iteration random bounds checks per difficulty, replay/best-score tracking, quiz shuffling, scoring, and EOF handling.
- Session statistics are in-memory only and reset on exit.

## Learning Outcomes

Conditional game flow, loops, `Scanner` validation, records/enums, and deterministic unit testing with injected randomness.
