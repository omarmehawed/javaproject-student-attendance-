#!/usr/bin/env bash
set -e

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$PROJECT_DIR"

if ! command -v java >/dev/null 2>&1; then
    if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
        export PATH="$JAVA_HOME/bin:$PATH"
    elif [ -x "$HOME/.local/jdk/bin/java" ]; then
        export PATH="$HOME/.local/jdk/bin:$PATH"
    else
        echo "Error: java not found. Install JDK 17 or newer and add its bin/ folder to PATH."
        exit 1
    fi
fi

if [ ! -f "out/Main.class" ]; then
    echo "Compiled classes not found. Running build first..."
    bash "scripts/build.sh"
fi

if [ ! -d "assets" ]; then
    echo "Warning: assets/ folder not found in $PROJECT_DIR. Icons may not display."
fi

echo "Starting Attendly (ensure MySQL is running on localhost:3306)..."
UI_SCALE="${UI_SCALE:-1.5}"
java -Dsun.java2d.uiScale="$UI_SCALE" -cp "out:lib/*" Main
