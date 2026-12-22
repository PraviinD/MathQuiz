#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
core="app/src/main/java/com/example/mathquizapplication"
javac -encoding UTF-8 --release 8 -d "$out" "$core/Difficulty.java" "$core/QuizSession.java" "$core/PasswordHasher.java" tools/MathQuizCoreChecks.java
java -cp "$out" com.example.mathquizapplication.MathQuizCoreChecks
