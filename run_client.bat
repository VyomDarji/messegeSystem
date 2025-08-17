@echo off
echo =====================================
echo Starting Chat Client
echo =====================================
echo.
echo Make sure the server is running before connecting!
echo.

:: Check if classes directory exists
if not exist "classes" (
    echo Classes directory not found!
    echo Please run compile.bat first.
    pause
    exit /b 1
)

:: Run the client
echo Starting client GUI...
java -cp classes client.ChatClientGUI
