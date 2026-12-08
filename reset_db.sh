#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

echo "============================================================"
echo "  RESET DATABASE - Flight Reservation System (mydb)"
echo "============================================================"
echo

if [[ "${1:-}" != "-y" && "${1:-}" != "--yes" ]]; then
    echo "WARNING: This will DELETE all current rows in 'mydb' and"
    echo "restore the original sample data from seed_data.sql."
    echo
    read -r -p "Type Y to continue or anything else to cancel: " CONFIRM
    if [[ ! "$CONFIRM" =~ ^[Yy]$ ]]; then
        echo "Cancelled."
        exit 0
    fi
    echo
fi

if ! command -v javac >/dev/null 2>&1 || ! command -v java >/dev/null 2>&1; then
    echo "[ERROR] Java JDK (javac/java) not found in PATH. Please install JDK 17+."
    exit 1
fi

if ! ls lib/mysql-connector-j-*.jar >/dev/null 2>&1; then
    echo "[ERROR] MySQL JDBC driver (lib/mysql-connector-j-*.jar) not found."
    exit 1
fi

if [[ ! -f "seed_data.sql" ]]; then
    echo "[ERROR] seed_data.sql not found in project root."
    exit 1
fi

mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out src/DBConnection.java src/ResetDatabase.java
java -cp "out:lib/*" ResetDatabase
