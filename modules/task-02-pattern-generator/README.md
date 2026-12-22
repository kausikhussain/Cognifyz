# Task 02 — Interactive Number Pattern Generator

- **Level:** Level 1 — Beginner
- **Official Objective:** Utilize nested loops to control the structure of number patterns.
- **Entry Point:** `com.cognifyz.lab.task02.PatternGeneratorApp`

## Supported Patterns

All 5 core required patterns plus 2 bonus patterns:

| # | Pattern | Valid Rows | Notes |
|---:|---|---:|---|
| 1 | Increasing Number Triangle | `1–15` | Left-aligned `1..i` with uniform digit width |
| 2 | Repeated-Row Number Pyramid | `1–15` | Centered repeated row number |
| 3 | Inverted Number Pyramid | `1–15` | Centered shrinking rows `n..1` |
| 4 | Palindromic Number Pyramid | `1–9` | Centered `1..i..1` |
| 5 | Number Diamond *(bonus)* | `1–9` | Half-height `n` producing `2n - 1` lines |
| 6 | Floyd's Triangle | `1–15` | Sequential integers `1..120`, aligned columns |
| 7 | Pascal's Triangle *(bonus)* | `1–13` | `long` arithmetic; max `C(12,6) = 924` (≤ 51 cols) |

## Implementation Approach

Each pattern generator in `PatternGenerator` is a pure static method using nested `for` loops and returning a `\n`-delimited `String` with zero trailing spaces. Centered layouts compute `gap = (cellWidth % 2 == 1) ? 1 : 2` so `(cellWidth + gap) / 2` is always an exact integer half-stride.

## Build & Run

```bash
./mvnw -pl modules/task-02-pattern-generator verify
java -jar modules/task-02-pattern-generator/target/task-02-pattern-generator-1.0.0.jar
```

## Known Limitations

- Row limits intentionally cap output dimensions to stay readable in standard 80-column terminals.

## Learning Outcomes

Nested loops, dynamic string generation, integer centering math, overflow-safe `long` tabulation, exact-output unit testing.
