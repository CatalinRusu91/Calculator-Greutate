#!/usr/bin/env bash
# Compiles and runs core unit tests locally with Gradle's bundled Kotlin compiler.
# Usage: tools/localtest/run.sh   (exit 0 = all tests pass)
set -euo pipefail
cd "$(dirname "$0")/../.."
L=/opt/gradle/lib
STDLIB=$(ls $L/kotlin-stdlib-2*.jar | head -1)
CP=$(ls $L/kotlin-*.jar $L/trove4j*.jar $L/annotations-*.jar $L/kotlinx-coroutines-core-jvm*.jar 2>/dev/null | tr '\n' ':')
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
SRC=$(find core/src/main/kotlin core/src/test/kotlin tools/localtest -name '*.kt')
java -cp "$CP" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -nowarn -no-stdlib -cp "$STDLIB" -d "$OUT" $SRC 2>&1 | grep -v '^Picked up' || true
if [ -z "$(find "$OUT" -name '*.class' | head -1)" ]; then echo "COMPILE FAILED"; exit 1; fi
java -cp "$OUT:$STDLIB" localtest.RunnerKt "$OUT" 2>&1 | grep -v '^Picked up'
exit "${PIPESTATUS[0]}"
