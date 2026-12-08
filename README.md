# Flight Reservation & Airport Scheduling System

**CSC 380 – Fundamentals of Database Systems (Phase 2)**  
**Group 19 — Fall 2026 / 2027**

| Student Name | Student ID |
| :--- | :--- |
| Abdulrahman Alamer | `445102743` |
| Abdulelah Alhusaini | `446100854` |
| Mansour Alrifdan | `446102776` |

---

## Overview

A Java Swing desktop GUI application connected via JDBC to our Phase 1 MySQL relational database (`mydb`). It manages airport ground infrastructure, airline fleets, flight schedules, passenger profiles, reservations, ticketing, payment receipts, and boarding passes across all **11 normalized tables**.

### Key Features
* **Full CRUD + Live Search** across all 11 tables (`Airport`, `Terminal`, `Gate`, `Airline`, `Aircraft`, `Flight`, `Passenger`, `Booking`, `PaymentReceipt`, `Ticket`, `BoardingPass`).
* **Dynamic Foreign Key Dropdowns (`JComboBox`):** Automatically fetch parent records from MySQL and refresh every time you switch tabs.
* **Live Multi-Table `JOIN` Dashboard:** Filter flights by **Origin**, **Destination**, and **Status**, and search full passenger itineraries across bookings, payments, tickets, flights, and boarding passes.
* **Client + Database Constraint Validation:**
  * Distinct departure & arrival airports, and valid `scheduled_arrival > scheduled_departure` timestamp validation.
  * Positive `Aircraft.total_capacity` and `manufacture_year` in `1970–2026`.
  * Non-negative financial amounts (`Booking.total_amount`, `PaymentReceipt.amount_paid`, `Ticket.fare_price`) and positive `BoardingPass.sequence_number`.
  * Clear dialog messages for MySQL `UNIQUE`, `1:1`, and `FOREIGN KEY` (`RESTRICT` / `SET NULL` / `CASCADE`) constraints.
* **One-Click Build & Run Scripts (`run.bat` / `run.sh`):** Automatically clean old `.class` files, recompile `src/*.java` with `javac`, and launch the app so you always run the latest code.

---

## Database Schema Summary (`mydb`)

| Domain | Tables | Key Relationships |
| :--- | :--- | :--- |
| **Airport Infrastructure** | `airport`, `terminal`, `gate` | `Airport (1:M) Terminal (1:M) Gate` |
| **Airlines & Flights** | `airline`, `aircraft`, `flight` | `Airline (1:M) Aircraft`, `Airline (1:M) Flight`, `Airport (M:N) Flight` (departure & arrival FKs), `Gate (1:M) Flight` (`ON DELETE SET NULL`) |
| **Passengers & Bookings** | `passenger`, `booking`, `paymentreceipt`, `ticket`, `boardingpass` | `Booking (1:1) PaymentReceipt`, `Passenger (M:N) Flight` via `Ticket`, `Ticket (1:1) BoardingPass` |

---

## Repository Structure

```text
Flight Reservation & Airport Scheduling System/
├── .gitignore
├── README.md
├── run.bat                              # Windows one-click clean compile (javac) + run
├── run.sh                               # macOS / Linux clean compile (javac) + run
├── reset_db.bat                         # Windows one-click wipe & re-seed mydb from seed_data.sql
├── reset_db.sh                          # macOS / Linux wipe & re-seed mydb from seed_data.sql
├── flight_schema.mwb                    # MySQL Workbench ER diagram (Phase 1)
├── seed_data.sql                        # Sample data script for mydb
├── lib/
│   └── mysql-connector-j-26.10.0.jar    # MySQL JDBC Driver (already included)
└── src/
    ├── DBConnection.java                # MySQL JDBC connection helper & error diagnostics
    ├── ComboItem.java                   # Key/label wrapper for FK JComboBoxes
    ├── CrudTablePanel.java              # Reusable Insert/Update/Delete/Search panel
    ├── DashboardPanel.java              # Multi-table JOIN lookup dashboard
    ├── ResetDatabase.java               # Truncates all 11 tables & re-seeds from seed_data.sql
    └── MainApp.java                     # Main JFrame wiring Dashboard + all 11 tabs & validators
```

---

## Prerequisites

1. **Java JDK 17 or later** (OpenJDK or Oracle JDK — works natively on Windows x64, Windows ARM64, macOS, and Linux).  
   Verify with: `java -version` and `javac -version`.
2. **XAMPP** — Provides local MySQL/MariaDB (`127.0.0.1:3306`) and phpMyAdmin.
3. **MySQL Workbench** — Used to Forward Engineer `flight_schema.mwb` into `mydb`.
4. **VS Code** (optional, or any terminal/IDE).

> The MySQL JDBC driver (`lib/mysql-connector-j-26.10.0.jar`) is already included in this repository—no separate download required.

---

## Step 1: Clone the Repository

```bash
git clone https://github.com/iD7m1/Flight-Reservation-And-Airport-Scheduling-System.git
cd Flight-Reservation-And-Airport-Scheduling-System
```

---

## Step 2: Database Setup (XAMPP + MySQL Workbench)

1. **Start XAMPP:**
   * Open **XAMPP Control Panel** and click **Start** on **Apache** and **MySQL** (port `3306`).

2. **Create the `mydb` Schema from `flight_schema.mwb`:**
   * Open `flight_schema.mwb` in **MySQL Workbench**.
   * Go to **Model → Model Options → MySQL** and set **Target MySQL Version** to **`5.7`** *(required so Workbench omits MySQL 8's `VISIBLE` keyword, which MariaDB rejects)*.
   * Go to **Database → Forward Engineer...** (`Ctrl + G`).
   * Connect to `127.0.0.1`, port `3306`, user `root`, empty password (click *Continue Anyway* if warned about MariaDB), and finish the wizard.
   * Confirm **`mydb`** now contains all **11 tables**.

3. **Import Sample Data (`seed_data.sql`):**
   * Open **phpMyAdmin** at `http://localhost/phpmyadmin`.
   * Select **`mydb`** in the left sidebar → **Import** tab → choose **`seed_data.sql`** → click **Import** (or paste its contents into the **SQL** tab and click **Go**).

> **Custom MySQL Port/Password?** Update `URL`, `USER`, or `PASSWORD` inside `src/DBConnection.java`, then run the script below—it will recompile automatically.

---

## Step 3: Build & Run the Application

### Option 1: Run Script (Recommended — Always Compiles Latest Code)

The included run scripts clean `out/`, run `javac` on all files in `src/`, and immediately launch `MainApp`.

* **Windows (Double-click or PowerShell / CMD):**
  Double-click **`run.bat`** in File Explorer, or run from the project folder:
  ```powershell
  .\run.bat
  ```

* **macOS / Linux:**
  ```bash
  chmod +x run.sh
  ./run.sh
  ```

### Option 2: Manual Compile & Run

* **Windows (PowerShell):**
  ```powershell
  mkdir out -Force
  javac -encoding UTF-8 -cp "lib/*" -d out src/*.java
  java -cp "out;lib/*" MainApp
  ```

* **macOS / Linux (Bash / Zsh):**
  ```bash
  mkdir -p out
  javac -encoding UTF-8 -cp "lib/*" -d out src/*.java
  java -cp "out:lib/*" MainApp
  ```

---

## Resetting Database Data (Clean Re-Seed)

Need a fresh database after testing or right before your demo? Run the reset script to wipe all 11 tables, reset `AUTO_INCREMENT` counters, and re-insert everything from `seed_data.sql` automatically (no phpMyAdmin needed):

* **Windows:** Double-click **`reset_db.bat`**, or run:
  ```powershell
  .\reset_db.bat
  # Or skip confirmation prompt:
  .\reset_db.bat -y
  ```
* **macOS / Linux:**
  ```bash
  chmod +x reset_db.sh
  ./reset_db.sh
  # Or skip confirmation prompt:
  ./reset_db.sh -y
  ```

---

## Quick Demo Guide (Presentation Day)

* **Before Presenting:**
  * Bring **2 printed A4 Landscape copies** of the ER diagram.
  * Start XAMPP **MySQL** and confirm `seed_data.sql` is loaded cleanly.
  * Ensure all 3 group members are present.
* **Suggested 3-Minute Walkthrough:**
  1. **Multi-Table `JOIN` Search (`Dashboard & Search`):** Filter flights `RUH` → `DXB` (returns `XY205` and `EK816`) and search `Abdulrahman` in Passenger Itineraries.
  2. **Insert with FK ComboBox & 1:1 Constraint (`Payment Receipts (1:1)`):** Select unpaid booking **`BK1004`** from the dropdown and click **Insert**. *(Optional: try inserting a second receipt for `BK1004` to showcase the live `1:1` `UNIQUE` constraint popup.)*
  3. **Issue 1:1 Boarding Pass (`Boarding Passes (1:1)`):** Select **`Ticket #5`** (intentionally left without a boarding pass in `seed_data.sql`) and a gate, then click **Insert**.
  4. **Update (`Flights`):** Select **`SV1020`**, update its status or assigned gate via the ComboBox, and click **Update**.
  5. **Delete (`Payment Receipts (1:1)`):** Select the test receipt created for `BK1004` and click **Delete**.

---

## Troubleshooting

| Issue | Solution |
| :--- | :--- |
| `javac` or `java` not found | Install JDK 17+ and ensure its `bin` folder is added to your system `PATH`. |
| `Communications link failure` | Start **MySQL** in **XAMPP Control Panel** and verify port `3306` is listening. |
| `Syntax error near 'VISIBLE'` in Workbench | Go to **Model → Model Options → MySQL**, set **Target MySQL Version** to `5.7`, and re-run Forward Engineer. |
| `Table 'mydb.paymentreceipt' doesn't exist` (Linux) | Linux MySQL is case-sensitive by default (`lower_case_table_names=0`), while `flight_schema.mwb` uses PascalCase table names. Configure `lower_case_table_names=1` or use XAMPP on Windows/macOS. |
| `Error: Could not find or load main class MainApp` | Use `.\run.bat` / `./run.sh`, or verify `;` on Windows (`"out;lib/*"`) vs `:` on macOS/Linux (`"out:lib/*"`). |

---

## Team Git Workflow

Always pull the latest changes before editing, then push your updates:

```bash
git pull origin main
git add .
git commit -m "Describe your change"
git push origin main
```
