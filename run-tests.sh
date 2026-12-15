#!/usr/bin/env bash
set -euo pipefail
IFS=$'\n\t'

SCRIPT_DIR="$(cd -- "$(dirname -- "$(readlink -f -- "$0")")" && pwd)"
cd "$SCRIPT_DIR"

echo "Starting Java tests build..."

command -v java >/dev/null || { echo "ERROR: java not found in PATH" >&2; exit 1; }

if [ ! -f gradlew ]; then
    echo "ERROR: gradlew not found in $SCRIPT_DIR" >&2
    exit 1
fi
[ -x gradlew ] || { echo "Making gradlew executable..."; chmod +x gradlew; }

echo "Running clean + tests..."
./gradlew clean test

if [ -d allure-results ] && [ -n "$(ls -A allure-results 2>/dev/null)" ]; then
    echo "Allure results: $SCRIPT_DIR/allure-results"
else
    echo "WARNING: allure-results/ is empty or missing" >&2
fi

echo "Build completed successfully!"