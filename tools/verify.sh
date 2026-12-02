#!/usr/bin/env bash
# تمام تستهای قابل اجرا بدون دستگاه واقعی
set -eu
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

rm -rf tests/jvm/out && mkdir -p tests/jvm/out
find tests/jvm/stubs \
  java/com/hamrahman/mylife/core/PersianDate.java \
  java/com/hamrahman/mylife/core/Crypto.java \
  java/com/hamrahman/mylife/core/ActionParser.java \
  java/com/hamrahman/mylife/core/SettingsGuard.java \
  java/com/hamrahman/mylife/core/Planner.java \
  java/com/hamrahman/mylife/core/HardDay.java \
  java/com/hamrahman/mylife/core/Models.java \
  java/com/hamrahman/mylife/core/QuickCaptureParser.java \
  java/com/hamrahman/mylife/core/UiDigits.java \
  java/com/hamrahman/mylife/core/DailyAdvisor.java \
  java/com/hamrahman/mylife/core/AssistantEngine.java \
  java/com/hamrahman/mylife/core/AssistantEngine.java \
  tests/jvm/TestRunner.java -name '*.java' > tests/jvm/sources.txt
javac -encoding UTF-8 -d tests/jvm/out @tests/jvm/sources.txt
java -cp tests/jvm/out tests.TestRunner
python3 tests/test_migration.py
node tests/visual_engine.test.js
python3 tests/test_static.py
