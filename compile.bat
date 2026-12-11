@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac --release 17 -encoding UTF-8 -cp "lib/*" -d out @sources.txt
if errorlevel 1 (
    echo Compilation failed.
    exit /b 1
)
echo Compilation succeeded.
