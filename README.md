# 🎓 CampusCare - Student Complaint Management System
**Course:** 26MCD1L211: Advanced Database Management System Practical (ADBMS)  
**Total Marks:** 50 (Formative Assessment: 20 Marks across Phase 1–4, Summative Assessment: 30 Marks [25 Demo + 5 Viva])  
**Architecture:** 3NF Relational Schema • MySQL 8.0 • Client & Server Transaction Engine • Modern Glassmorphism UI

---

## ⚡ Quick Start: 2 Ways to Run

### Method 1: Open in VS Code & "Go Live" (Instant 1-Click - 0 Setup Required)
> **Best for Presentation & Viva:** Runs 100% locally in your browser with full client relational storage, instant logins, live query execution, and ACID transactions!

1. Open **Visual Studio Code**.
2. Click **File -> Open Folder...** and select this project folder:
   ```
   StudentComplaintSystem-fixed
   ```
3. Click the **"Go Live"** button on the bottom status bar of VS Code (or right-click `index.html` -> **"Open with Live Server"**).
4. The system opens automatically at `http://127.0.0.1:5500/` (or port 5503)!
   - All 4 phases, interactive SQL workbench, student filing, and officer resolution work immediately!

---

### Method 2: Run with Java Backend & MySQL
If your examiner asks to run via Java / command line:
1. Double click `run.bat` (or open terminal in folder and run `.\run.bat`).
2. Open your browser at:
   ```
   http://localhost:8085
   ```
3. To load the MySQL database (optional): double click `setup-mysql.bat`.

---

## 📌 Syllabus Blueprint Alignment Matrix (26MCD1L211)

| Phase | Blueprint Requirement | Implementation Details | Files & Deliverables |
| :--- | :--- | :--- | :--- |
| **Phase 1** | **Data Modelling and Dataset Design**<br>• Real-world dataset identification<br>• ER model with relationships & constraints<br>• Relational Schema conversion<br>• **Normalization up to 3NF** | • Real-world university grievance domain with 7 core entities.<br>• Cardinalities: 1:N (Students to Complaints, Departments to Complaints, Staff to Complaints), 1:1 (Complaint to Resolution).<br>• Detailed normalization analysis proving 1NF, 2NF, and 3NF compliance (eliminated all partial & transitive dependencies). | • `database/Phase1_Data_Modelling_and_3NF.md`<br>• `database/schema.sql` (Lines 1–110)<br>• Web SQL Workbench Phase 1 tab<br>• Visual ER Diagram on Home Page |
| **Phase 2** | **Database Creation and Data Preparation**<br>• DDL tables with primary & foreign keys<br>• Constraints (`CHECK`, `UNIQUE`, `NOT NULL`)<br>• Rich DML insertion of real-world datasets<br>• Aggregates (`COUNT`, `AVG`, `MIN`, `MAX`) & `GROUP BY` | • DDL statements for `departments`, `categories`, `students`, `staff`, `complaints`, `resolutions`, `audit_logs`.<br>• Domain constraints: `CHECK (rating BETWEEN 1 AND 5)`, `CHECK (sla_hours > 0)`, `ENUM` for priorities & statuses.<br>• 15+ pre-seeded realistic grievances across campus departments.<br>• Data summary queries with `GROUP BY` and `HAVING`. | • `database/schema.sql` (Lines 111–180)<br>• `web/sql-workbench.html` (Phase 2 tab)<br>• Interactive SQL Workbench Query Runner |
| **Phase 3** | **Data Querying & Analytical Operations**<br>• Multi-table Joins (`INNER`, `LEFT`, `RIGHT`)<br>• Nested & Correlated Subqueries<br>• Reusable SQL Views<br>• Stored Procedures & Functions | • Reusable Views: `vw_active_complaints` (joins 5 tables) & `vw_department_performance`.<br>• Correlated subquery identifying departments with complaint counts exceeding campus average.<br>• Stored Procedure `sp_register_complaint` with automated tracking ID calculation and SLA deadline resolution. | • `database/schema.sql` (Lines 181–265)<br>• `web/sql-workbench.html`<br>• Views & Stored Procedures Tab |
| **Phase 4** | **Data Integrity & Transaction Handling**<br>• Transaction commands (`COMMIT`, `ROLLBACK`, `SAVEPOINT`)<br>• Atomicity demonstration in realistic scenarios<br>• Concurrency control & isolation levels<br>• Final dataset validation | • Stored Procedure `sp_resolve_complaint` wrapped in `START TRANSACTION ... COMMIT` ensuring complaints, resolutions, and audit logs update atomically.<br>• `sp_reassign_with_savepoint` demonstrating rollback to savepoint on simulated error.<br>• Audit trail logging table tracking every status change. | • `database/schema.sql` (Lines 266–325)<br>• `web/admin-portal.html` (Resolve Modal)<br>• `web/sql-workbench.html` (Phase 4 tab) |

---

## 🔑 Pre-Seeded 1-Click Demo Accounts

On `login.html` or the Home page, click any persona card to auto-fill and sign in:

| Role | Username / Identifier | Password | Name & Scenario |
| :--- | :--- | :--- | :--- |
| **Student** | `26MCA001` | `student123` | **Rahul Sharma** (Hosteller, Cauvery C-304, filed water heater & mess complaints) |
| **Student** | `26MCA014` | `student123` | **Ananya Iyer** (Day Scholar, filed fee receipt double debit issue) |
| **Hostel Warden** | `warden@university.edu` | `officer123` | **Dr. Rajiv Mathur** (Chief Warden & Grievance Officer for residential complaints) |
| **Network Admin** | `amit.it@university.edu` | `officer123` | **Mr. Amit Saxena** (Technician handling WiFi & LAN outages) |
| **Academic Dean** | `admin@university.edu` | `admin123` | **Dean Dr. Ramesh Sharma** (Full administrative privileges) |

---

## 🎯 1-Minute Live Presentation Walkthrough Script (25 Marks Demo)

Follow these exact steps during your practical presentation:

1. **Step 1: Open Home Page (`index.html`)**
   - Point out the **26MCD1L211 Blueprint Alignment Matrix** card.
   - Point out the **7-Table ER Architecture Diagram** displaying table relationships, Primary Keys (🔑), and Foreign Keys (🔗).
   - Use the **☀️ / 🌙 theme button** in the navbar to show high-contrast presentation mode for projectors.

2. **Step 2: Show Phase 1 & 2 in SQL Workbench (`sql-workbench.html`)**
   - Click **"⚡ SQL Workbench"** in the navigation bar.
   - Click **"Phase 1: 3NF Normalization Proof"** tab to explain how 0NF anomalies were eliminated through 1NF, 2NF, and 3NF.
   - On the query dropdown, select **"Phase 2: DML Aggregate Functions & Department GROUP BY"** and click **"Execute Query"**.
   - Show the live results table and SQL buffer.

3. **Step 3: Show Phase 3 Joins & Subqueries**
   - In SQL Workbench, select **"Phase 3: Multi-Table Joins & Reusable Relational View"** and click **"Execute Query"** (shows `vw_active_complaints` joining 5 tables).
   - Select **"Phase 3: Correlated Subquery"** to demonstrate departments exceeding campus average complaint volume.

4. **Step 4: Demonstrate Student Grievance Lifecycle**
   - Click **"Sign In"** -> click **"Rahul Sharma (Student)"**.
   - Click **"✍️ Lodge New Grievance"**.
   - Click a quick scenario template (e.g. **"📶 WiFi Outage"** or **"⚡ Electrical Fault"**).
   - Click **"Submit Grievance"** -> notice the auto-assigned Tracking ID (e.g. `GRV-2026-1007`) and computed SLA deadline!

5. **Step 5: Demonstrate Phase 4 ACID Transaction Resolution**
   - Sign out, and log in as **"Dr. Rajiv Mathur (Hostel Warden)"**.
   - On an open complaint, click **"Resolve ✍️"**.
   - Point out the **Phase 4 Atomic Transaction Lifecycle**:
     `START TRANSACTION -> UPDATE complaints -> INSERT resolutions -> INSERT audit_logs -> COMMIT`.
   - Enter resolution notes and click **"Commit Resolution"**.
   - Click **"Audit 📜"** on the resolved complaint to show the immutable audit trail!

---

## 🗣️ Top 5 Viva Voce Questions & Model Answers (5 Marks Viva)

*(Click the floating **"🎓 Viva & Demo Helper"** button anywhere on the website to view the complete cheat sheet!)*

* **Q1: How did you achieve 3NF normalization in this system?**  
  *Answer:* 2NF was achieved because all tables use single-column primary keys (no composite candidate keys, eliminating partial dependencies). 3NF was achieved by removing transitive dependencies: `complaint -> category -> sla_hours` was separated into `categories`, and `complaint -> department -> hod, email` was separated into `departments`.
* **Q2: What is ACID, and where did you demonstrate Atomicity?**  
  *Answer:* ACID stands for Atomicity, Consistency, Isolation, and Durability. In procedure `sp_resolve_complaint`, updating the complaint status, inserting into `resolutions`, and logging in `audit_logs` are executed in a single atomic transaction. A failure in any step triggers a `ROLLBACK`.
* **Q3: What is the difference between a SQL View and a Stored Procedure?**  
  *Answer:* A View (e.g., `vw_active_complaints`) is a virtual table representing a stored SELECT query used for reusable joins. A Stored Procedure (e.g., `sp_register_complaint`) contains executable business logic, accepts parameters, performs DDL/DML, and handles transactions.
* **Q4: Why use foreign key cascade actions (`ON DELETE CASCADE` vs `RESTRICT`)?**  
  *Answer:* We use `ON DELETE CASCADE` for dependent entities like `resolutions` and `audit_logs` so child records clean up automatically. We use `ON DELETE RESTRICT` for master tables like `departments` to prevent accidental loss of referential integrity.
* **Q5: What is the purpose of a SAVEPOINT?**  
  *Answer:* A `SAVEPOINT` creates a checkpoint inside an active transaction. If an error occurs, `ROLLBACK TO SAVEPOINT` allows undoing only a specific operation without rolling back the entire transaction.
