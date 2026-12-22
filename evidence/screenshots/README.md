# Manual Screenshot Capture Checklist

No fabricated or mock terminal images are included in this repository. Capture these real screenshots locally and save them here (`evidence/screenshots/`).

## Build, Repository & Launcher
- [ ] `01-repo-tree.png` — IDE explorer showing `modules/`, `docs/`, `evidence/`, `scripts/`, `mvnw`, `checkstyle.xml`, `.github/workflows/ci.yml`.
- [ ] `02-mvnw-verify.png` — Terminal showing `.\mvnw.cmd -B clean verify` `BUILD SUCCESS` (63 tests, 0 Checkstyle violations).
- [ ] `03-unified-launcher.png` — `developer-lab-launcher-1.0.0.jar` main menu showing Levels 1–3.

## Level 1
- [ ] `04-task01-game.png` — Startup, invalid/out-of-range guess, winning round (and optionally losing round or quiz review).
- [ ] `05-task02-patterns.png` — All patterns (`Increasing`, `Repeated`, `Inverted`, `Palindromic`, `Diamond`, `Floyd's`, `Pascal's`).

## Level 2
- [ ] `06-task03-crud.png` — Empty state, task creation (with rejected blank/`2026-02-30`), table view, update (`updatedAt`), delete confirmation.
- [ ] `07-task04-converter.png` — Rejecting `NaN`/`-300`, `100 °C → 212.00 °F`, `100 °F → 37.78 °C`, session history.

## Level 3
- [ ] `08-task05-json-create.png` — Task 05 creating tasks alongside raw `data/tasks.json`.
- [ ] `09-task05-restart-update-delete.png` — Restarted JVM loading saved tasks, updating `#1`, deleting `#2`, showing updated JSON.
- [ ] `10-task06-scrape-and-export.png` — Live `books.toscrape.com` & `quotes.toscrape.com` scrape results + exported CSV and JSON.
- [ ] `11-task06-security-errors.png` — Live `not-a-url`, `../evil.csv` traversal rejection, and `http://127.0.0.1:8080/admin` SSRF block.
