#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
chmod +x ./mvnw

echo "=== Verifying Cognifyz Developer Lab ==="
java -version
./mvnw -B clean verify

echo ""
echo "=== Checking runnable JAR artifacts ==="
for jar in \
  modules/task-01-number-game/target/task-01-number-game-1.0.0.jar \
  modules/task-02-pattern-generator/target/task-02-pattern-generator-1.0.0.jar \
  modules/task-03-crud-manager/target/task-03-crud-manager-1.0.0.jar \
  modules/task-04-temperature-converter/target/task-04-temperature-converter-1.0.0.jar \
  modules/task-05-persistent-manager/target/task-05-persistent-manager-1.0.0.jar \
  modules/task-06-web-scraper/target/task-06-web-scraper-1.0.0.jar \
  modules/developer-lab-launcher/target/developer-lab-launcher-1.0.0.jar; do
  if [[ ! -f "$jar" ]]; then
    echo "MISSING ARTIFACT: $jar" >&2
    exit 1
  fi
  echo "  [OK] $jar"
done

echo ""
echo "All checks completed successfully."
