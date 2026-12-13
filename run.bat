@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

set DRIVER=lib\sqlite-jdbc-3.47.1.0.jar
if not exist "%DRIVER%" (
    echo Error: SQLite JDBC driver missing at %DRIVER%
    pause
    exit /b 1
)

if not exist build mkdir build

echo Compiling Attendly...
dir /s /b src\*.java > build\sources.txt
javac --release 17 -cp "%DRIVER%" -d build @build\sources.txt
if errorlevel 1 (
    echo Compilation failed. Ensure JDK 17 or newer is installed and on PATH.
    pause
    exit /b 1
)

echo Launching Attendly...
java -cp "build;%DRIVER%" Main
endlocal
