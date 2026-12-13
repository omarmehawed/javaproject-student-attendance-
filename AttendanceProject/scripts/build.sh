#!/usr/bin/env bash
set -e

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$PROJECT_DIR"

if ! command -v javac >/dev/null 2>&1; then
    if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
        export PATH="$JAVA_HOME/bin:$PATH"
    elif [ -x "$HOME/.local/jdk/bin/javac" ]; then
        export PATH="$HOME/.local/jdk/bin:$PATH"
    else
        echo "Error: javac not found. Install JDK 17 or newer and add its bin/ folder to PATH."
        exit 1
    fi
fi

mkdir -p out

SOURCES=()
while IFS= read -r -d '' file; do
    SOURCES+=("$file")
done < <(find src -name "*.java" -print0)

javac -encoding UTF-8 -Xlint:all,-serial -cp "lib/*" -d out "${SOURCES[@]}"
echo "Build succeeded. Compiled classes are in: $PROJECT_DIR/out"
