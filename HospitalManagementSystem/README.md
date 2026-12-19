# Hospital Management System (Java Swing + MySQL)

A desktop-based Hospital Management System built with **Java Swing**, **JDBC**, and **MySQL** for a Semester 3 Object-Oriented Programming AAT mini project.

## Prerequisites
- **Java JDK 8+** (verified with JDK 27)
- **MySQL 5.7+ or 8.0+** (or XAMPP / WAMP / MySQL Community Server)
- **MySQL Connector/J** (included in `lib/mysql-connector-java-5.1.46-bin.jar`)

## Setup & Run Instructions (Windows)

### 1. Import the Database
Start your MySQL server and run:
```powershell
mysql -u root -p < sql\hospital_management.sql
```
*(If your MySQL `root` user has a password, update `PASSWORD` in `src/database/DBConnection.java`.)*

### 2. Compile the Project
```powershell
cd HospitalManagementSystem
mkdir out -Force
$files = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -cp "lib\mysql-connector-java-5.1.46-bin.jar" -d out $files
```

### 3. Run the Application
```powershell
java -cp "out;lib\mysql-connector-java-5.1.46-bin.jar" main.Main
```

### Default Login Credentials
- **Username:** `admin` | **Password:** `admin123`
- **Username:** `staff` | **Password:** `staff123`
