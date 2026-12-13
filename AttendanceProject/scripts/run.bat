@echo off
setlocal

cd /d "%~dp0.."

where java >nul 2>nul
if errorlevel 1 (
    echo Error: java not found. Install JDK 17 or newer and add its bin folder to PATH.
    exit /b 1
)

if not exist "out\Main.class" (
    echo Compiled classes not found. Running build first...
    call "scripts\build.bat"
    if errorlevel 1 exit /b 1
)

if not exist "assets" (
    echo Warning: assets\ folder not found in the project root. Icons may not display.
)

echo Starting Attendly (ensure MySQL is running on localhost:3306)...
java -cp "out;lib\*" Main
if errorlevel 1 (
    echo Application exited with an error. Make sure MySQL is running and DBConnection.java settings are correct.
    exit /b 1
)
endlocal
