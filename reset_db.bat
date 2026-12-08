@echo off
setlocal EnableDelayedExpansion

cd /d "%~dp0"

echo ============================================================
echo   RESET DATABASE - Flight Reservation System (mydb)
echo ============================================================
echo.

if /I not "%~1"=="-y" if /I not "%~1"=="--yes" (
    echo WARNING: This will DELETE all current rows in 'mydb' and
    echo restore the original sample data from seed_data.sql.
    echo.
    set /p CONFIRM="Type Y to continue or anything else to cancel: "
    if /I not "!CONFIRM!"=="Y" (
        echo Cancelled.
        pause
        exit /b 0
    )
    echo.
)

where javac >nul 2>&1
if errorlevel 1 (
    echo [ERROR] 'javac' was not found in PATH. Please install Java JDK 17+.
    pause
    exit /b 1
)

if not exist "lib\mysql-connector-j-*.jar" (
    echo [ERROR] MySQL JDBC driver ^(lib\mysql-connector-j-*.jar^) not found.
    pause
    exit /b 1
)

if not exist "seed_data.sql" (
    echo [ERROR] seed_data.sql not found in project root.
    pause
    exit /b 1
)

if not exist "out" mkdir "out"
javac -encoding UTF-8 -cp "lib\*" -d out src\DBConnection.java src\ResetDatabase.java
if errorlevel 1 (
    echo [ERROR] Failed to compile ResetDatabase.java.
    pause
    exit /b 1
)

java -cp "out;lib\*" ResetDatabase
if errorlevel 1 (
    echo.
    pause
    exit /b 1
)

echo.
if /I not "%~1"=="-y" if /I not "%~1"=="--yes" pause
endlocal
