# Hospital Management System (MediCare HMS)

A desktop-based **Hospital Management System** built using **Java Swing**, **MySQL**, and **JDBC** for a Semester 3 Object-Oriented Java Programming AAT Mini Project.

---

## Features

1. **Login System**: Username & password authentication against MySQL with SHA-256 password hashing and clean logout.
2. **Live Dashboard**: Displays real-time MySQL statistics (Total Patients, Total Doctors, Total Appointments, Completed Appointments, Total Billing Revenue), current date, and quick navigation cards.
3. **Patient Management**: Register, view, update, delete, and search patients by ID or name.
4. **Doctor Management**: Add, view, update, delete, and search doctors by ID, name, or specialization.
5. **Appointment Management**: Book appointments for existing patients & doctors, update details, mark completed, or cancel.
6. **Billing & Receipts**: Auto-fetches doctor consultation fee, adds additional charges, saves bills via a JDBC transaction (marking the appointment `Completed`), and displays/prints a formatted receipt.

---

## Prerequisites (Windows)

- **Java JDK 17+** (verified with JDK 27)
- **MySQL Server 8.0+** (or XAMPP / MySQL Workbench)
- **MySQL Connector/J** (`mysql-connector-j-*.jar`) placed inside the `lib/` folder

---

## Setup & Run Instructions

### 1. Import the MySQL Database
Open MySQL Workbench or MySQL CLI and run:
```sql
SOURCE sql/hospital_management.sql;
```
This creates the `hospital_management` database, all 5 tables, foreign key constraints, and sample data.

### 2. Configure Database Credentials
Open `src/database/DBConnection.java` and update `DB_PASSWORD` (default is `"root"`), or pass it at runtime with `-Dhms.db.password=yourpassword`.

### 3. Add the MySQL JDBC Driver
Download `mysql-connector-j-8.x.x.jar` (or `9.x.x.jar`) from MySQL's official site and place it in:
```text
HospitalManagementSystem/lib/mysql-connector-j.jar
```

### 4. Compile & Run (PowerShell)
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
javac -d out $files
java -cp "out;lib/*" main.Main
```

### Default Login Credentials
- **Username**: `admin` | **Password**: `admin123`
- **Username**: `staff` | **Password**: `staff123`

---

## Documentation

- [AAT Report & Diagrams](docs/AAT_REPORT_AND_DIAGRAMS.md)
- [Presentation & Viva Guide](docs/VIVA_AND_PRESENTATION_GUIDE.md)
