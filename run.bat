@echo off
cd /d "%~dp0"
if not exist out\com\wastemanagement\WasteManagementApp.class (
    call compile.bat
    if errorlevel 1 exit /b 1
)
java -cp "out;lib/*" com.wastemanagement.WasteManagementApp
