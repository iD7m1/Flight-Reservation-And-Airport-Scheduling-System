#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

echo "============================================================"
echo "  Flight Reservation & Airport Scheduling System (CSC 380)"
echo "============================================================"
echo

if ! command -v javac >/dev/null 2>&1 || ! command -v java >/dev/null 2>&1; then
    echo "[ERROR] Java JDK (javac/java) not found in PATH. Please install JDK 17+."
    exit 1
fi

if ! ls lib/mysql-connector-j-*.jar >/dev/null 2>&1; then
    echo "[ERROR] MySQL JDBC driver (lib/mysql-connector-j-*.jar) not found."
    exit 1
fi

echo "[1/2] Cleaning previous build and compiling latest Java sources..."
rm -rf out
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java

echo "[2/2] Compilation succeeded! Launching application..."
echo "(Make sure XAMPP MySQL is running on 127.0.0.1:3306)"
echo

java -cp "out:lib/*" MainApp
