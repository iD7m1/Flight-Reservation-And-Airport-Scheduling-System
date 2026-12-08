# Flight Reservation & Airport Scheduling System

**CSC 380 – Fundamentals of Database Systems (Phase 2)**  
**Group 19 — Fall 2026 / 2027**

| Student Name | Student ID |
| :--- | :--- |
| Abdulrahman Alamer | 445102743 |
| Abdulelah Alhusaini | 446100854 |
| Mansour Alrifdan | 446102776 |

---

## Overview

A Java Swing desktop GUI application connected via JDBC to our Phase 1 MySQL relational database (`mydb`). It manages airport infrastructure, airline fleets, flight schedules, passenger profiles, reservations, ticketing, payment receipts, and boarding passes across all **11 tables**.

### Key Features
* **Full CRUD + Search** on all 11 tables (`Airport`, `Terminal`, `Gate`, `Airline`, `Aircraft`, `Flight`, `Passenger`, `Booking`, `PaymentReceipt`, `Ticket`, `BoardingPass`).
* **Dynamic Foreign Key ComboBoxes (`JComboBox`):** Automatically load parent records from MySQL and refresh whenever you switch tabs.
* **Live Multi-Table `JOIN` Dashboard:** Filter flights by Origin, Destination, and Status, and search full passenger itineraries across bookings, payments, tickets, and boarding passes.
* **Constraint Validation:** Enforces and displays database integrity errors (`UNIQUE`, `FOREIGN KEY`, `1:1` constraints, distinct departure/arrival airports, and valid schedule timestamps).

---

## Repository Structure

Make sure all of the following files are inside your project folder before pushing to GitHub:

```text
Flight Reservation & Airport Scheduling System/
├── .gitignore
├── README.md
├── flight_schema.mwb                  # MySQL Workbench ER diagram (Phase 1)
├── seed_data.sql                      # Sample data script for mydb
├── lib/
│   └── mysql-connector-j-*.jar        # MySQL JDBC Driver
└── src/
    ├── DBConnection.java              # MySQL JDBC connection helper
    ├── ComboItem.java                 # Key/label wrapper for FK JComboBoxes
    ├── CrudTablePanel.java            # Reusable Insert/Update/Delete/Search panel
    ├── DashboardPanel.java            # Multi-table JOIN lookup dashboard
    └── MainApp.java                   # Main JFrame wiring all 11 tabs + Dashboard
```

---

## Prerequisites (For Teammates)

Before running the project, make sure you have:
1. **Java JDK (17 or later)** — OpenJDK or Oracle JDK (works natively on Windows x64, Windows ARM64, and macOS). Verify with `java -version` and `javac -version`.
2. **XAMPP** — Provides the local MySQL/MariaDB server (`127.0.0.1:3306`) and phpMyAdmin.
3. **MySQL Workbench** — Used to forward engineer `flight_schema.mwb` into XAMPP.
4. **VS Code** (or any terminal/IDE).

*(You do **not** need to download the MySQL Connector/J driver separately—it is already included in the `lib/` folder of this repository.)*

---

## Step 1: Clone the Repository

Open PowerShell (Windows) or Terminal (macOS/Linux) and run:

```bash
git clone https://github.com/<YOUR-USERNAME>/<YOUR-REPO-NAME>.git
cd "<YOUR-REPO-NAME>"
```

---

## Step 2: Database Setup (XAMPP + MySQL Workbench)

1. **Start XAMPP:**
   * Open **XAMPP Control Panel** and click **Start** on both **Apache** and **MySQL**.
   * Confirm **MySQL** is running on port `3306`.

2. **Create the `mydb` Schema from `flight_schema.mwb`:**
   * Open `flight_schema.mwb` in **MySQL Workbench**.
   * Go to **Model → Model Options → MySQL** and set **Target MySQL Version** to **`5.7`** *(important: XAMPP uses MariaDB, which rejects MySQL 8's `VISIBLE` index keyword)*.
   * Go to **Database → Forward Engineer...** (`Ctrl + G`).
   * Connect to `127.0.0.1`, port `3306`, user `root`, empty password (click *Continue Anyway* if Workbench warns about MariaDB), and click **Next** until execution finishes.
   * Confirm the **`mydb`** schema with all **11 tables** now exists.

3. **Insert the Sample Data (`seed_data.sql`):**
   * Open **phpMyAdmin** at `http://localhost/phpmyadmin`.
   * Click **`mydb`** in the left sidebar.
   * Click the **Import** tab, choose **`seed_data.sql`** from this repository, and click **Import** (or paste its contents into the **SQL** tab and click **Go**).

> **Note:** If your local XAMPP MySQL uses a custom port or password, update `URL`, `USER`, or `PASSWORD` inside `src/DBConnection.java` before compiling.

---

## Step 3: Compile and Run the Application

Open the project folder in **VS Code**, open the integrated terminal (`Ctrl + ~`), and run the commands for your operating system:

### Windows (PowerShell)
```powershell
mkdir out -Force
javac -cp "lib/*" -d out src/*.java
java -cp "out;lib/*" MainApp
```

### macOS / Linux (Bash / Zsh)
```bash
mkdir -p out
javac -cp "lib/*" -d out src/*.java
java -cp "out:lib/*" MainApp
```

---

## Quick Demo Guide (For Presentation Day)

* **Pre-Demo Checklist:**
  * Print a hard copy (**A4 Landscape**) of the ER diagram.
  * Ensure XAMPP **MySQL** is running and `seed_data.sql` has been imported.
  * All 3 group members present.
* **Suggested Walkthrough:**
  1. **Search (`Dashboard & Search`):** Filter flights from `RUH` to `DXB` and search `Abdulrahman` in the passenger itinerary section to show live `JOIN` queries.
  2. **Insert with FK ComboBoxes (`Payment Receipts (1:1)`):** Select unpaid booking **`BK1004`** from the Booking ComboBox and click **Insert**. *(Optional: try inserting a second receipt for `BK1004` to demonstrate the `1:1` `UNIQUE` constraint error dialog.)*
  3. **Insert 1:1 Boarding Pass (`Boarding Passes (1:1)`):** Ticket **`#5`** intentionally has no boarding pass yet—select it from the Ticket ComboBox and a gate from the Gate ComboBox to issue one live.
  4. **Update (`Flights`):** Click flight **`SV1020`**, change its status or assigned gate via the ComboBox, and click **Update**.
  5. **Delete (`Payment Receipts (1:1)`):** Select the test receipt created for `BK1004` and click **Delete**.

---

## Troubleshooting

| Issue | Fix |
| :--- | :--- |
| `Error: Could not find or load main class MainApp` | Make sure `javac` succeeded without errors and that you used `;` on Windows (`"out;lib/*"`) or `:` on macOS/Linux (`"out:lib/*"`). |
| `MySQL JDBC Driver not found` | Confirm the `mysql-connector-j-*.jar` file is inside the `lib/` folder and you are running the command from the project root directory. |
| `Communications link failure` | Start **MySQL** in the **XAMPP Control Panel** and verify it is listening on port `3306`. |
| `Syntax error near 'VISIBLE'` in Workbench | In MySQL Workbench, open **Model → Model Options → MySQL**, set **Target MySQL Version** to `5.7`, and re-run Forward Engineer. |

---

## Uploading the Project to GitHub (Owner Instructions)

Before uploading, make sure these files are all inside your project folder:
* `src/` (all 5 `.java` files)
* `lib/` (your `mysql-connector-j-*.jar` file)
* `flight_schema.mwb`
* `seed_data.sql`
* `README.md`

### 1. Create a `.gitignore` file
Create a `.gitignore` file in the project root so compiled `.class` files are excluded while your source code, `.jar`, `.mwb`, and `.sql` files are all tracked. Run this in PowerShell from your project folder:

```powershell
@"
# Compiled class files
out/
*.class

# OS & IDE clutter
.DS_Store
Thumbs.db
.vscode/
"@ | Out-File -FilePath .gitignore -Encoding utf8
```

### 2. Create an Empty Repository on GitHub
1. Go to [github.com/new](https://github.com/new).
2. Name it (for example: `csc380-flight-reservation-system`).
3. Leave **"Add a README file"** and **".gitignore"** **unchecked** (since we already have them locally), then click **Create repository**.
4. Copy the repository HTTPS URL (`https://github.com/<YOUR-USERNAME>/<YOUR-REPO-NAME>.git`).

### 3. Initialize, Commit, and Push Everything
Run these commands in PowerShell inside `C:\Users\alame\Desktop\Flight Reservation & Airport Scheduling System`:

```powershell
git init
git branch -M main
git add README.md .gitignore flight_schema.mwb seed_data.sql src/ lib/
git status
```

Check the `git status` output to confirm that all 5 Java files in `src/`, the `.jar` file in `lib/`, `flight_schema.mwb`, `seed_data.sql`, and `README.md` are listed in green (and `out/` is **not** listed). Then commit and push:

```powershell
git commit -m "Initial commit: CSC 380 Phase 2 Flight Reservation & Airport Scheduling System"
git remote add origin https://github.com/<YOUR-USERNAME>/<YOUR-REPO-NAME>.git
git push -u origin main
```

### 4. Pushing Future Updates
Whenever you make changes later:

```powershell
git add .
git commit -m "Describe your change"
git push
```