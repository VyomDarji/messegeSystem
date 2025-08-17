@echo off
echo =====================================
echo Starting Chat Server
echo =====================================
echo.
echo Server will start on port 12345
echo Press Ctrl+C to stop the server
echo.

:: Check if classes directory exists
if not exist "classes" (
    echo Classes directory not found!
    echo Please run compile.bat first.
    pause
    exit /b 1
)

:: Run the server
echo Starting server...
java -cp classes server.ChatServer

pause
