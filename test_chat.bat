@echo off
echo =====================================
echo Java Chat Application - Quick Test
echo =====================================
echo.
echo This script will help you test the chat application.
echo.
echo INSTRUCTIONS:
echo 1. First, start the server (this window)
echo 2. Then open another command prompt and run run_client.bat
echo 3. You can open multiple clients to test multi-user chat
echo.
echo Press any key to start the server...
pause

echo.
echo =====================================
echo Starting Chat Server for Testing
echo =====================================
echo.

:: Check if compiled
if not exist "classes" (
    echo Compiling first...
    call compile.bat
    echo.
)

:: Run server
echo Starting server on port 12345...
echo Open run_client.bat in other windows to connect clients.
echo.
java -cp classes server.ChatServer
