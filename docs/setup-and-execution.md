# Setup & Execution Guide

## Prerequisites

- **JDK 17 or newer** (verified on Oracle JDK `23.0.1`)
- No global Maven installation is required — use the included **Maven Wrapper** (`./mvnw` on Linux/macOS, `.\mvnw.cmd` on Windows).
- Internet access is needed only for the first dependency download and live web scraping in Task 06.

## Build, Test, Style Check & Coverage

### Windows (PowerShell / CMD)

```powershell
.\mvnw.cmd -B clean verify
# or:
.\scripts\run-all-tests.bat
```

### Linux / macOS (Bash)

```bash
chmod +x mvnw scripts/*.sh
./mvnw -B clean verify
# or:
bash scripts/verify-project.sh
```

## Run the Optional Unified Launcher

```bash
java -jar modules/developer-lab-launcher/target/developer-lab-launcher-1.0.0.jar
```

## Run Each Task Independently

```bash
# Level 1
java -jar modules/task-01-number-game/target/task-01-number-game-1.0.0.jar
java -jar modules/task-02-pattern-generator/target/task-02-pattern-generator-1.0.0.jar

# Level 2
java -jar modules/task-03-crud-manager/target/task-03-crud-manager-1.0.0.jar
java -jar modules/task-04-temperature-converter/target/task-04-temperature-converter-1.0.0.jar

# Level 3 (cd into module folder so data/tasks.json and output/ stay inside the module)
(cd modules/task-05-persistent-manager && java -jar target/task-05-persistent-manager-1.0.0.jar)
(cd modules/task-06-web-scraper && java -jar target/task-06-web-scraper-1.0.0.jar)
```

### Helpful Flags

- All tasks: `--no-color` (or `NO_COLOR=1`) / `--color`
- Task 05: `--data-file <path>` (default: `data/tasks.json`)
- Task 06: `--output-dir <path>` (default: `output/`), `--delay-ms <ms>` (default: `1000`)
- Windows PowerShell tip: quote `-D` JVM flags (e.g., `"-Dfile.encoding=UTF-8"`).
