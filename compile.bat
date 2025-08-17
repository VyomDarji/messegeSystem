@echo off
echo =====================================
echo Compiling Java Chat Application
echo =====================================

:: Create classes directory if it doesn't exist
if not exist "classes" mkdir classes

:: Compile all Java files
echo Compiling source files...
javac -cp . -d classes src/utils/*.java src/server/*.java src/client/*.java

if %ERRORLEVEL% == 0 (
    echo.
    echo =====================================
    echo Compilation successful!
    echo =====================================
    echo.
    echo You can now run:
    echo   - run_server.bat    [to start the server]
    echo   - run_client.bat    [to start a client]
    echo.
) else (
    echo.
    echo =====================================
    echo Compilation failed!
    echo Please check the error messages above.
    echo =====================================
)

pause
