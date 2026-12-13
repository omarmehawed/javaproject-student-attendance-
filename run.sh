#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

# Locate javac / java (JAVA_HOME -> ~/.local/jdk -> PATH)
if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
    JAVAC="$JAVA_HOME/bin/javac"
    JAVA="$JAVA_HOME/bin/java"
elif [ -x "$HOME/.local/jdk/bin/javac" ]; then
    JAVAC="$HOME/.local/jdk/bin/javac"
    JAVA="$HOME/.local/jdk/bin/java"
elif command -v javac >/dev/null 2>&1; then
    JAVAC="javac"
    JAVA="java"
else
    echo "Error: JDK 17+ (javac/java) not found. Set JAVA_HOME or install JDK." >&2
    exit 1
fi

DRIVER="lib/sqlite-jdbc-3.47.1.0.jar"
if [ ! -f "$DRIVER" ]; then
    echo "Error: SQLite JDBC driver missing at $DRIVER" >&2
    exit 1
fi

mkdir -p build
echo "Compiling Attendly..."
"$JAVAC" --release 17 -cp "$DRIVER" -d build $(find src -name "*.java")

echo "Launching Attendly..."
exec "$JAVA" -cp "build:$DRIVER" Main
