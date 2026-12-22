# Unified Launcher — `developer-lab-launcher`

Provides a single organized console menu for **Cognifyz Developer Lab** covering all three levels and all six tasks. It is **optional** and does not replace running any task module independently.

## Build & Run

```bash
./mvnw -pl modules/developer-lab-launcher -am verify
java -jar modules/developer-lab-launcher/target/developer-lab-launcher-1.0.0.jar
```

Every sub-task exposes a `launch(Scanner, PrintStream, String[])` method so exiting a task returns cleanly to the launcher menu without closing `System.in`.
