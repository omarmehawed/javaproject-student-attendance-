@echo off
setlocal enabledelayedexpansion

cd /d "%~dp0.."

where javac >nul 2>nul
if errorlevel 1 (
    echo Error: javac not found. Install JDK 17 or newer and add its bin folder to PATH.
    exit /b 1
)

if not exist "out" mkdir "out"

set "SOURCES="
for /r "src" %%f in (*.java) do (
    set "SOURCES=!SOURCES! "%%f""
)

javac -encoding UTF-8 -Xlint:all,-serial -cp "lib\*" -d "out" !SOURCES!
if errorlevel 1 (
    echo Build failed.
    exit /b 1
)

echo Build succeeded. Compiled classes are in out\
endlocal
