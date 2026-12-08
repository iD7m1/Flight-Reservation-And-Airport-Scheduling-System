@echo off
setlocal EnableDelayedExpansion

cd /d "%~dp0"

echo ============================================================
echo   Flight Reservation ^& Airport Scheduling System (CSC 380)
echo ============================================================
echo.

where javac >nul 2>&1
if errorlevel 1 (
    echo [ERROR] 'javac' was not found in PATH.
    echo Please install Java JDK 17+ and ensure its bin folder is in PATH.
    pause
    exit /b 1
)

where java >nul 2>&1
if errorlevel 1 (
    echo [ERROR] 'java' was not found in PATH.
    echo Please install Java JDK 17+ and ensure its bin folder is in PATH.
    pause
    exit /b 1
)

if not exist "lib\mysql-connector-j-*.jar" (
    echo [ERROR] MySQL JDBC driver ^(lib\mysql-connector-j-*.jar^) not found.
    pause
    exit /b 1
)

echo [1/2] Cleaning previous build and compiling latest Java sources...
if exist "out" rmdir /s /q "out"
mkdir "out"

javac -encoding UTF-8 -cp "lib\*" -d out src\*.java
if errorlevel 1 (
    echo.
    echo [ERROR] Compilation failed. Please check the errors above.
    pause
    exit /b 1
)

echo [2/2] Compilation succeeded! Launching application...
echo ^(Make sure XAMPP MySQL is running on 127.0.0.1:3306^)
echo.

java -cp "out;lib\*" MainApp
if errorlevel 1 (
    echo.
    echo [ERROR] Application exited with an error.
    pause
    exit /b 1
)

endlocal
